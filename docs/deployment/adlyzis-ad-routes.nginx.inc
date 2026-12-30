# Include inside the existing ADlyzis HTTPS server.
# Define adlyzis_ad_sign_in and adlyzis_ad_requests in the nginx http context.

location = /ad/api/auth/sign-in {
    if ($request_method != POST) { return 405; }
    limit_req zone=adlyzis_ad_sign_in burst=2 nodelay;
    limit_req_status 429;
    client_max_body_size 4k;
    proxy_pass http://127.0.0.1:8767/api/auth/sign-in;
    proxy_connect_timeout 2s;
    proxy_read_timeout 20s;
}

location = /ad/api/auth/sign-out {
    if ($request_method != POST) { return 405; }
    limit_req zone=adlyzis_ad_requests burst=12 nodelay;
    limit_req_status 429;
    proxy_set_header Authorization $http_authorization;
    proxy_pass_request_body off;
    proxy_set_header Content-Length "";
    proxy_pass http://127.0.0.1:8767/api/auth/sign-out;
    proxy_connect_timeout 2s;
    proxy_read_timeout 20s;
}

location = /ad/api/wazuh/alerts {
    if ($request_method != GET) { return 405; }
    limit_req zone=adlyzis_ad_requests burst=12 nodelay;
    limit_req_status 429;
    proxy_set_header Authorization $http_authorization;
    proxy_pass_request_body off;
    proxy_set_header Content-Length "";
    proxy_pass http://127.0.0.1:8767/api/wazuh/alerts;
    proxy_connect_timeout 2s;
    proxy_read_timeout 20s;
}
