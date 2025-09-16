# PT插件管理

## 使用方法

### 宝塔配置

宝塔伪静态里新增以下配置

```nginx configuration

    location /plugins {
        index index.html index.php;
        try_files $uri $uri/ /plugins$is_args$args;
    }

```

配置文件里新增如下配置

```nginx configuration

    location /pt-api/ {
      proxy_set_header Host $http_host;
      proxy_set_header X-Real-IP $remote_addr;
      proxy_set_header REMOTE-HOST $remote_addr;
      proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
      proxy_pass http://localhost:9348/;
    
    }

```


