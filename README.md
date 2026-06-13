mvn -f auth-api/pom.xml clean package -DskipTests 
mvn -f data-api/pom.xml clean package -DskipTests
docker compose down -v 
docker compose up -d --build
1. Register User:

curl -X POST http://localhost:8080/api/auth/register \
-H "Content-Type: application/json" \
-d "{\"email\":\"test@test.com\",\"password\":\"123456\"}"

Expected response:

HTTP 201 Created
2. Login:

curl -X POST http://localhost:8080/api/auth/login \
-H "Content-Type: application/json" \
-d "{\"email\":\"test@test.com\",\"password\":\"123456\"}"

Example response:

{
  "token": "jwt-token-here"
}

Save the token for the next request.

3. Process Text

Replace <TOKEN> with the JWT returned from login.

curl -X POST http://localhost:8080/api/process \
-H "Authorization: Bearer <TOKEN>" \
-H "Content-Type: application/json" \
-d "{\"text\":\"hello world\"}"

Example response:

{
  "result": "DLROW OLLEH"
}

The data-api endpoint requires a valid internal token.

Valid request:

X-Internal-Token: internal123

Missing or invalid token:

HTTP 403 Forbidden

Example:

curl -X POST http://localhost:8081/api/transform \
-H "Content-Type: application/json" \
-d "{\"text\":\"hello\"}"

Expected:

HTTP 403 Forbidden
