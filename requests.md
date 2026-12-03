# Перевірка REST API (Windows PowerShell)

Запустіть `.\mvnw.cmd spring-boot:run` у першому терміналі. У другому виконайте команди по черзі. Після створення використовуйте фактичний ID з відповіді, а не фіксоване число.

## 1. Список — 200

```powershell
curl.exe -i http://localhost:8080/api/boardgames
```

## 2. Деталі — 200

```powershell
curl.exe -i http://localhost:8080/api/boardgames/1
```

## 3. Створення — 201

```powershell
$body = @{title='Chess';category='Strategy';minPlayers=2;maxPlayers=2;durationMinutes=30;price=500;coverUrl='/images/azul.svg';description='Test game'}
$body | ConvertTo-Json -Compress | Set-Content -Encoding ascii request.json
curl.exe -i -X POST http://localhost:8080/api/boardgames -H 'Content-Type: application/json' --data-binary '@request.json'
$id = Read-Host 'ID from response'
```

## 4. Оновлення — 200

```powershell
$body.price = 750
$body.title = 'New Chess'
$body | ConvertTo-Json -Compress | Set-Content -Encoding ascii request.json
curl.exe -i -X PUT "http://localhost:8080/api/boardgames/$id" -H 'Content-Type: application/json' --data-binary '@request.json'
```

## 5. Фільтр — 200

```powershell
curl.exe -i 'http://localhost:8080/api/boardgames?category=Strategy'
```

## 6. Видалення — 204

```powershell
curl.exe -i -X DELETE "http://localhost:8080/api/boardgames/$id"
```

## 7. Помилка — 404

```powershell
curl.exe -i "http://localhost:8080/api/boardgames/$id"
```

## 8. Валідація — 400

```powershell
$body.title = ''
$body.price = -1
$body | ConvertTo-Json -Compress | Set-Content -Encoding ascii request.json
curl.exe -i -X POST http://localhost:8080/api/boardgames -H 'Content-Type: application/json' --data-binary '@request.json'
Remove-Item request.json
```

## Pagination, sorting and filtering

```http
GET http://localhost:8080/api/boardgames/page?page=0&size=10&sort=price,asc
GET http://localhost:8080/api/boardgames/page?page=1&size=10&sort=price,asc
GET http://localhost:8080/api/boardgames/page?page=0&size=5&sort=price,desc&category=Стратегія
GET http://localhost:8080/api/boardgames/affordable
GET http://localhost:8080/api/boardgames/count?category=Стратегія
```

On a fresh database: 20 records, two pages of 10. The view returns games priced at most 1000. The function counts games by category, ignoring case.
