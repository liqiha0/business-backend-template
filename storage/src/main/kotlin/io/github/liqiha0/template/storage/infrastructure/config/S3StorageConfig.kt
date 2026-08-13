package io.github.liqiha0.template.storage.infrastructure.config

import io.github.liqiha0.template.storage.domain.service.ObjectStorage
import io.github.liqiha0.template.storage.domain.service.ObjectUrlService
import io.github.liqiha0.template.storage.domain.service.StorageRouteResolver
import io.github.liqiha0.template.storage.domain.service.StorageService
import io.github.liqiha0.template.storage.infrastructure.s3.S3ObjectStorage
import io.github.liqiha0.template.storage.infrastructure.s3.S3ObjectUrlService
import io.github.liqiha0.template.storage.infrastructure.service.DefaultStorageService
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Configuration
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import java.net.URI

@Configuration
@ConditionalOnProperty(prefix = "storage.s3", name = ["region", "endpoint"])
@EnableConfigurationProperties(S3StorageProperties::class)
class S3StorageConfig {

    @Bean
    fun s3CredentialsProvider(properties: S3StorageProperties): AwsCredentialsProvider {
        val accessKeyId = properties.accessKeyId
        val secretAccessKey = properties.secretAccessKey
        if (accessKeyId.isNullOrBlank() || secretAccessKey.isNullOrBlank()) {
            return DefaultCredentialsProvider.create()
        }

        val sessionToken = properties.sessionToken
        val credentials = if (sessionToken.isNullOrBlank()) {
            AwsBasicCredentials.create(accessKeyId, secretAccessKey)
        } else {
            AwsSessionCredentials.create(accessKeyId, secretAccessKey, sessionToken)
        }
        return StaticCredentialsProvider.create(credentials)
    }

    @Bean
    fun s3Client(
        properties: S3StorageProperties,
        credentialsProvider: AwsCredentialsProvider,
    ): S3Client {
        val endpoint = properties.endpoint.trim()
        require(endpoint.isNotEmpty()) { "storage.s3.endpoint must not be blank" }

        val builder = S3Client.builder()
            .region(Region.of(properties.region))
            .credentialsProvider(credentialsProvider)
            .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
            .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)

        if (properties.pathStyleAccess) {
            builder.serviceConfiguration(
                S3Configuration.builder()
                    .pathStyleAccessEnabled(true)
                    .build()
            )
        }

        builder.endpointOverride(URI.create(endpoint))

        return builder.build()
    }

    @Bean
    fun s3Presigner(
        properties: S3StorageProperties,
        credentialsProvider: AwsCredentialsProvider,
    ): S3Presigner {
        val endpoint = properties.endpoint.trim()
        require(endpoint.isNotEmpty()) { "storage.s3.endpoint must not be blank" }

        val builder = S3Presigner.builder()
            .region(Region.of(properties.region))
            .credentialsProvider(credentialsProvider)

        if (properties.pathStyleAccess) {
            builder.serviceConfiguration(
                S3Configuration.builder()
                    .pathStyleAccessEnabled(true)
                    .build()
            )
        }

        builder.endpointOverride(URI.create(endpoint))

        return builder.build()
    }

    @Bean
    @ConditionalOnMissingBean(StorageRouteResolver::class)
    fun storageRouteResolver(
        properties: S3StorageProperties,
    ): StorageRouteResolver {
        return ConfigStorageRouteResolver(properties)
    }

    @Bean
    @ConditionalOnMissingBean(ObjectStorage::class)
    fun objectStorage(
        s3Client: S3Client,
    ): ObjectStorage {
        return S3ObjectStorage(s3Client)
    }

    @Bean
    @ConditionalOnMissingBean(ObjectUrlService::class)
    fun objectUrlService(
        properties: S3StorageProperties,
        s3Client: S3Client,
        s3Presigner: S3Presigner,
    ): ObjectUrlService {
        return S3ObjectUrlService(
            properties = properties,
            s3Client = s3Client,
            s3Presigner = s3Presigner,
        )
    }

    @Bean
    @ConditionalOnMissingBean(StorageService::class)
    fun storageService(
        routeResolver: StorageRouteResolver,
        objectStorage: ObjectStorage,
        objectUrlService: ObjectUrlService,
    ): StorageService {
        return DefaultStorageService(
            routeResolver = routeResolver,
            objectStorage = objectStorage,
            objectUrlService = objectUrlService,
        )
    }
}
