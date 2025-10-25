
### ✅ 关键点总结

1.  **后端安全**：
    -   `/api/hmrc/callback` 在 `SecurityFilterChain` 中被明确放行（`permitAll()`）。
    -   用户身份通过 `state` 绑定，而非回调请求中的认证信息。
2.  **前端交互**：
    -   使用 `window.location.href` 进行顶级导航，避免 CORS。
    -   不使用 `HttpClient` 发起授权请求。
3.  **安全性**：
    -   `state` 防 CSRF。
    -   PKCE 防 `code` 拦截。
    -   `code_verifier` 仅在服务端存储。

这套代码可以直接作为你项目的起点。记得替换配置文件中的占位符（如 `client-id`, URLs）并集成到你的持久化层（如用 Redis 替换 `ConcurrentHashMap`）。
