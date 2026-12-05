# GitHubUsers (Seminar 13, Retrofit)

Muslima Odiljonova

A one-screen app that loads GitHub users with Retrofit.

<details>
<summary>Demo video (max 40 s)</summary>

<!-- Drag the video file here on GitHub -->

</details>

## Scenario in the video

1. **Happy path:** open the app, the progress circle shows, then 5 logins load (`per_page = 5`). Tap a login and its `id` and `avatarUrl` show under it.
2. **Failure path:** turn airplane mode on and tap Retry. The screen shows "No network". Tap Retry 3 times; after the 3rd failure, Retry is hidden and "Open Wi-Fi settings" shows.
3. **Recovery path:** turn airplane mode off, go back to the app and load again. The list loads and the counter goes back to 0.
4. **404:** tap "Debug: load unknown user". The screen shows "Server error: 404".
5. **Optional:** the `Authorization` header in Logcat with `Level.HEADERS`.

## Items

| # | What | Where |
|---|------|-------|
| 1 | retrofit 2.9.0, converter-gson 2.9.0, logging-interceptor 4.10.0, INTERNET permission | `gradle/libs.versions.toml`, `app/build.gradle.kts`, `AndroidManifest.xml` |
| 2 | `User` with `@SerializedName("avatar_url")`. Misspelled `avatarUrll` → no crash, value is `null` | `data/User.kt` |
| 3 | `GitHubService` with `users()` and `user(@Path login)` | `data/GitHubService.kt` |
| 4 | Retrofit builder. Without the trailing slash: `IllegalArgumentException: baseUrl must end in /` | `data/ApiInstance.kt` |
| 5 | `LaunchedEffect` → `vm.load()` → `StateFlow` → `LazyColumn` (key = id) | `ui/UsersViewModel.kt`, `ui/UsersScreen.kt` |
| 6 | `@Query("per_page")` = 5, tap a login → `user(login)` | `ui/UsersScreen.kt` |
| 7 | `UiState`: Loading / Success / Error | `ui/UiState.kt` |
| 8 | `ApiInstance.createService(...)`, Retrofit built once `by lazy` | `data/ApiInstance.kt` |
| 9 | `HttpLoggingInterceptor`: BASIC in debug, NONE in release | `data/ApiInstance.kt` |
| 10 | `safeApiCall` + `ApiResult`, Retry counter, Wi-Fi settings | `data/ApiResult.kt`, `ui/UsersViewModel.kt` |

**Exception without the INTERNET permission:** `java.lang.SecurityException: Permission denied (missing INTERNET permission?)`

## How a call travels

```
UsersScreen
  LaunchedEffect(Unit) { vm.load() }
        |
UsersViewModel.load()
  viewModelScope.launch { safeApiCall { service.users(5) } }
        |
GitHubService.users(5)          <- my interface, Retrofit made the real object
  Retrofit reads @GET("/users") and @Query("per_page")
  and builds the request: GET https://api.github.com/users?per_page=5
        |
OkHttpClient
  AuthInterceptor adds the Authorization header
  HttpLoggingInterceptor writes the request to Logcat
  OkHttp sends it to the server and gets the answer
        |
GsonConverterFactory
  turns the JSON text into List<User>
  ("avatar_url" -> avatarUrl, unknown keys are skipped)
        |
safeApiCall
  OK            -> ApiResult.Success(users)
  IOException   -> ApiResult.NetworkError   ("No network")
  HttpException -> ApiResult.HttpError(404) ("Server error: 404")
        |
UsersViewModel puts UiState in the StateFlow -> UsersScreen draws it
```
