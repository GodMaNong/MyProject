蓝湖地址：

[02_扩展产品-蓝湖 (lanhuapp.com)](https://lanhuapp.com/web/#/item/project/stage?tid=789817d2-e54f-4412-bddd-61e526b9548d&pid=6cc645e4-4493-4906-bde0-167080acfe0a)

注意ai发起接口请求的时候若要保持流式输出需要nginx代理的时候加入以下配置

proxy_buffering off; 

proxy_request_buffering off; 

proxy_http_version 1.1;

 proxy_set_header Connection "";

