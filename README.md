# OnlineBooks

Backend de audiobooks desenvolvido com Java 17, Spring Boot 3.3.3, PostgreSQL, JWT e MinIO.

## Requisitos

- Java 17
- Maven
- Docker
- PostgreSQL
- MinIO

## Perfil de desenvolvimento

```powershell
setx SPRING_PROFILES_ACTIVE dev
setx DB_PASSWORD "sua-senha"
setx AWS_S3_ENDPOINT "http://localhost:9000"
setx AWS_S3_BUCKET "audiobook-files-dev"
setx AWS_S3_PATH_STYLE "true"
setx AWS_ACCESS_KEY_ID "minioadmin"
setx AWS_SECRET_ACCESS_KEY "minioadmin"
```

## Executar

```powershell
mvn clean package
java -jar target/onlinebooks-0.0.1-SNAPSHOT.jar
```

Por padrão, o servidor usa a porta configurada em `SERVER_PORT` ou `8080`.

Swagger disponível em:

```text
http://localhost:8081/swagger-ui/index.html
```

## Endpoints principais

- `POST /auth/register`
- `POST /auth/login`
- `GET /books`
- `GET /books/{id}`
- `POST /books` - administrador
- `PUT /books/{id}` - administrador
- `DELETE /books/{id}` - administrador
- `POST /books/{id}/audio` - administrador
- `POST /books/{id}/text` - administrador
- `GET /stream/books/{bookId}`
- `GET /stream/books/{bookId}/read`
- `GET /categories`
- `POST/PUT/DELETE /categories` - administrador
- `GET/POST/DELETE /favorites`
- `GET/POST /history`

As respostas públicas de livro não incluem chaves internas do MinIO. O conteúdo é acessado pelos endpoints presigned de streaming.

## Storage

O MinIO é usado localmente e não exige AWS S3 pago. O bucket padrão é `audiobook-files-dev`.

```powershell
docker start onlinebooks-postgres
docker start minio-audiobook
```