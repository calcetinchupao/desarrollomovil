package cl.gallardo.luminapro.data
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

private var DEFAULT_BASE_URL = "http://192.168.1.145:8000/"

fun setDefaultBaseUrl(baseUrl: String) {
    DEFAULT_BASE_URL = if (baseUrl.endsWith('/')) baseUrl else "$baseUrl/"
}

interface LuminaApi {
    @GET("/projects")
    suspend fun getProjects(): List<ProjectDto>

    @POST("/projects")
    suspend fun createProject(@Body body: ProjectCreateDto): ProjectDto

    @PUT("/projects/{id}")
    suspend fun updateProject(@Path("id") id: String, @Body body: ProjectCreateDto): ProjectDto

    @DELETE("/projects/{id}")
    suspend fun deleteProject(@Path("id") id: String)

    @GET("/health")
    suspend fun health(): HealthDto
}

fun createLuminaApi(baseUrl: String = DEFAULT_BASE_URL): LuminaApi {
    val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
    val client = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .build()
    val normalized = if (baseUrl.endsWith('/')) baseUrl else "$baseUrl/"
    val retrofit = Retrofit.Builder()
        .baseUrl(normalized)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    return retrofit.create(LuminaApi::class.java)
}

// --- API Externa de ejemplo (Cat Facts) ---
data class CatFactsResponse(val data: List<CatFact>)
data class CatFact(val fact: String, val length: Int)

interface ExternalApi {
    @GET("facts")
    suspend fun getCatFacts(@Query("limit") limit: Int = 3): CatFactsResponse
}

fun createExternalApi(): ExternalApi {
    val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
    val client = OkHttpClient.Builder().addInterceptor(logging).build()
    val retrofit = Retrofit.Builder()
        .baseUrl("https://catfact.ninja/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    return retrofit.create(ExternalApi::class.java)
}
interface UsersApi {
    @GET("/users")
    suspend fun getUsers(): List<UserDto>

    @POST("/users")
    suspend fun createUser(@Body body: UserCreateDto): UserDto
}

fun createUsersApi(baseUrl: String = DEFAULT_BASE_URL): UsersApi {
    val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
    val client = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .build()
    val normalized = if (baseUrl.endsWith('/')) baseUrl else "$baseUrl/"
    val retrofit = Retrofit.Builder()
        .baseUrl(normalized)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    return retrofit.create(UsersApi::class.java)
}
interface ClientsApi {
    @GET("/clients")
    suspend fun getClients(): List<ClientDto>
    @POST("/clients")
    suspend fun createClient(@Body body: ClientCreateDto): ClientDto
    @PUT("/clients/{id}")
    suspend fun updateClient(@Path("id") id: String, @Body body: ClientCreateDto): ClientDto
    @DELETE("/clients/{id}")
    suspend fun deleteClient(@Path("id") id: String)
}

fun createClientsApi(baseUrl: String = DEFAULT_BASE_URL): ClientsApi {
    val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
    val client = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .build()
    val normalized = if (baseUrl.endsWith('/')) baseUrl else "$baseUrl/"
    val retrofit = Retrofit.Builder()
        .baseUrl(normalized)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    return retrofit.create(ClientsApi::class.java)
}
