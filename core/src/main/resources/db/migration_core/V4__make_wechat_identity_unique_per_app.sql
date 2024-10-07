alter table wechat_identity
    drop constraint wechat_identity_realm_open_id_key;

alter table wechat_identity
    add constraint wechat_identity_realm_app_id_open_id_key unique nulls not distinct (realm, app_id, open_id);
