# API cURL Test Cases

Base URL theo `application.yml`:

```bash
BASE_URL="http://localhost:8090/api"
TOKEN="<JWT_TOKEN>"
ADMIN_TOKEN="<ADMIN_JWT_TOKEN>"
USER_ID=1
TASK_ID=1
DAILY_TASK_ID=1
```

Luu y:
- `POST /auth/login`, `POST /users/sign-up`, va `POST /test/**` duoc whitelist trong security config. Cac API con lai can header `Authorization: Bearer <token>`.
- `PUT /users` va `DELETE /users` can role `ROLE_ADMIN`.
- Enum hop le:
  - `TaskStatus`: `READY`, `DONE`, `MISSED`, `MOVED`
  - `TaskType`: `DAILY`, `WEEKLY`, `MONTHLY`, `QUARTERLY`, `SEMIANNUAL`, `ANNUAL`
  - `ActionType`: `DAILY`, thu trong tuan, thang, `Q1`-`Q4`, `H1`-`H2`

## GET /test

### TC-001 - Kiem tra health/test endpoint

```bash
curl --request GET "$BASE_URL/test"
```

### TC-002 - Goi voi Accept JSON

```bash
curl --request GET "$BASE_URL/test" \
  --header "Accept: application/json"
```

### TC-003 - Goi voi token, van tra ve Hello

```bash
curl --request GET "$BASE_URL/test" \
  --header "Authorization: Bearer $TOKEN"
```

## POST /auth/login

### TC-004 - Dang nhap hop le

```bash
curl --request POST "$BASE_URL/auth/login" \
  --header "Content-Type: application/json" \
  --data '{
    "username": "testuser",
    "password": "Password123",
    "rememberMe": false
  }'
```

### TC-005 - Dang nhap voi rememberMe

```bash
curl --request POST "$BASE_URL/auth/login" \
  --header "Content-Type: application/json" \
  --data '{
    "username": "testuser",
    "password": "Password123",
    "rememberMe": true
  }'
```

### TC-006 - Sai mat khau

```bash
curl --request POST "$BASE_URL/auth/login" \
  --header "Content-Type: application/json" \
  --data '{
    "username": "testuser",
    "password": "wrong-password",
    "rememberMe": false
  }'
```

## POST /auth/logout

### TC-007 - Dang xuat voi token hop le

```bash
curl --request POST "$BASE_URL/auth/logout" \
  --header "Authorization: Bearer $TOKEN"
```

### TC-008 - Dang xuat khong co token

```bash
curl --request POST "$BASE_URL/auth/logout"
```

### TC-009 - Dang xuat voi token khong hop le

```bash
curl --request POST "$BASE_URL/auth/logout" \
  --header "Authorization: Bearer invalid.jwt.token"
```

## POST /users/sign-up

### TC-010 - Tao user hop le

```bash
curl --request POST "$BASE_URL/users/sign-up" \
  --header "Content-Type: application/json" \
  --data '{
    "userName": "testuser",
    "password": "Password123",
    "fullName": "Test User"
  }'
```

### TC-011 - Tao user trung username

```bash
curl --request POST "$BASE_URL/users/sign-up" \
  --header "Content-Type: application/json" \
  --data '{
    "userName": "testuser",
    "password": "Password123",
    "fullName": "Test User"
  }'
```

### TC-012 - Tao user thieu fullName

```bash
curl --request POST "$BASE_URL/users/sign-up" \
  --header "Content-Type: application/json" \
  --data '{
    "userName": "missingname",
    "password": "Password123",
    "fullName": ""
  }'
```

## GET /users

### TC-013 - Lay danh sach user mac dinh

```bash
curl --request GET "$BASE_URL/users" \
  --header "Authorization: Bearer $TOKEN"
```

### TC-014 - Lay danh sach user co phan trang

```bash
curl --request GET "$BASE_URL/users?pageNum=0&pageSize=5" \
  --header "Authorization: Bearer $TOKEN"
```

### TC-015 - Lay danh sach user khi khong co token

```bash
curl --request GET "$BASE_URL/users"
```

## PUT /users

### TC-016 - Admin cap nhat fullName

```bash
curl --request PUT "$BASE_URL/users" \
  --header "Authorization: Bearer $ADMIN_TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "userName": "testuser",
    "fullName": "Updated User",
    "enabled": true
  }'
```

### TC-017 - Admin cap nhat password

```bash
curl --request PUT "$BASE_URL/users" \
  --header "Authorization: Bearer $ADMIN_TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "userName": "testuser",
    "password": "NewPassword123"
  }'
```

### TC-018 - User thuong cap nhat user, ky vong bi tu choi

```bash
curl --request PUT "$BASE_URL/users" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "userName": "testuser",
    "fullName": "Blocked Update"
  }'
```

## DELETE /users

### TC-019 - Admin xoa user

```bash
curl --request DELETE "$BASE_URL/users?username=testuser" \
  --header "Authorization: Bearer $ADMIN_TOKEN"
```

### TC-020 - Xoa user khong ton tai

```bash
curl --request DELETE "$BASE_URL/users?username=notfound" \
  --header "Authorization: Bearer $ADMIN_TOKEN"
```

### TC-021 - User thuong xoa user, ky vong bi tu choi

```bash
curl --request DELETE "$BASE_URL/users?username=testuser" \
  --header "Authorization: Bearer $TOKEN"
```

## POST /curr-tasks

### TC-022 - Tao task DAILY hop le

```bash
curl --request POST "$BASE_URL/curr-tasks" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "title": "Clean kitchen",
    "description": "Daily kitchen cleaning",
    "userId": 1,
    "type": "DAILY",
    "status": "READY",
    "expectedTimes": 1,
    "currTimes": [
      {
        "status": "READY",
        "actionType": "DAILY"
      }
    ]
  }'
```

### TC-023 - Tao task WEEKLY hop le

```bash
curl --request POST "$BASE_URL/curr-tasks" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "title": "Clean bathroom",
    "description": "Weekly bathroom cleaning",
    "userId": 1,
    "type": "WEEKLY",
    "expectedTimes": 1,
    "currTimes": [
      {
        "status": "READY",
        "actionType": "MONDAY"
      }
    ]
  }'
```

### TC-024 - Tao task MONTHLY thieu expectedDay, ky vong loi schedule

```bash
curl --request POST "$BASE_URL/curr-tasks" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "title": "Monthly deep clean",
    "description": "Invalid monthly schedule",
    "userId": 1,
    "type": "MONTHLY",
    "currTimes": [
      {
        "status": "READY"
      }
    ]
  }'
```

## PUT /curr-tasks/{taskId}

### TC-025 - Cap nhat task DAILY

```bash
curl --request PUT "$BASE_URL/curr-tasks/$TASK_ID" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "title": "Clean kitchen updated",
    "description": "Updated description",
    "userId": 1,
    "type": "DAILY",
    "status": "READY",
    "expectedTimes": 1,
    "currTimes": [
      {
        "status": "READY",
        "actionType": "DAILY"
      }
    ]
  }'
```

### TC-026 - Cap nhat thanh MONTHLY hop le

```bash
curl --request PUT "$BASE_URL/curr-tasks/$TASK_ID" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "title": "Monthly deep clean",
    "description": "Run every month on day 15",
    "userId": 1,
    "type": "MONTHLY",
    "status": "READY",
    "expectedTimes": 1,
    "currTimes": [
      {
        "expectedDay": 15,
        "status": "READY"
      }
    ]
  }'
```

### TC-027 - Cap nhat task khong ton tai

```bash
curl --request PUT "$BASE_URL/curr-tasks/999999" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "title": "Not found task",
    "description": "Should fail",
    "userId": 1,
    "type": "DAILY",
    "currTimes": [
      {
        "status": "READY",
        "actionType": "DAILY"
      }
    ]
  }'
```

## DELETE /curr-tasks/{taskId}

### TC-028 - Xoa task hop le

```bash
curl --request DELETE "$BASE_URL/curr-tasks/$TASK_ID" \
  --header "Authorization: Bearer $TOKEN"
```

### TC-029 - Xoa task khong ton tai

```bash
curl --request DELETE "$BASE_URL/curr-tasks/999999" \
  --header "Authorization: Bearer $TOKEN"
```

### TC-030 - Xoa task khi khong co token

```bash
curl --request DELETE "$BASE_URL/curr-tasks/$TASK_ID"
```

## GET /curr-tasks

### TC-031 - Lay tat ca current task

```bash
curl --request GET "$BASE_URL/curr-tasks" \
  --header "Authorization: Bearer $TOKEN"
```

### TC-032 - Loc current task theo userId

```bash
curl --request GET "$BASE_URL/curr-tasks?userId=$USER_ID" \
  --header "Authorization: Bearer $TOKEN"
```

### TC-033 - Goi voi userId khong co du lieu

```bash
curl --request GET "$BASE_URL/curr-tasks?userId=999999" \
  --header "Authorization: Bearer $TOKEN"
```

## GET /curr-tasks/{taskId}

### TC-034 - Lay current task theo id hop le

```bash
curl --request GET "$BASE_URL/curr-tasks/$TASK_ID" \
  --header "Authorization: Bearer $TOKEN"
```

### TC-035 - Lay current task khong ton tai

```bash
curl --request GET "$BASE_URL/curr-tasks/999999" \
  --header "Authorization: Bearer $TOKEN"
```

### TC-036 - Lay current task khi khong co token

```bash
curl --request GET "$BASE_URL/curr-tasks/$TASK_ID"
```

## POST /daily-tasks/generate

### TC-037 - Generate daily task theo ngay cu the

```bash
curl --request POST "$BASE_URL/daily-tasks/generate" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "userId": 1,
    "taskDate": "2026-06-09"
  }'
```

### TC-038 - Generate daily task cho ngay hien tai

```bash
curl --request POST "$BASE_URL/daily-tasks/generate" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "userId": 1
  }'
```

### TC-039 - Generate daily task thieu userId

```bash
curl --request POST "$BASE_URL/daily-tasks/generate" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "taskDate": "2026-06-09"
  }'
```

## GET /daily-tasks

### TC-040 - Lay daily task theo user va ngay

```bash
curl --request GET "$BASE_URL/daily-tasks?userId=$USER_ID&taskDate=2026-06-09" \
  --header "Authorization: Bearer $TOKEN"
```

### TC-041 - Lay daily task theo user, mac dinh ngay hien tai

```bash
curl --request GET "$BASE_URL/daily-tasks?userId=$USER_ID" \
  --header "Authorization: Bearer $TOKEN"
```

### TC-042 - Lay daily task thieu userId

```bash
curl --request GET "$BASE_URL/daily-tasks?taskDate=2026-06-09" \
  --header "Authorization: Bearer $TOKEN"
```

## PATCH /daily-tasks/{dailyTaskId}/status

### TC-043 - Cap nhat status DONE

```bash
curl --request PATCH "$BASE_URL/daily-tasks/$DAILY_TASK_ID/status" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "status": "DONE"
  }'
```

### TC-044 - Cap nhat status MOVED

```bash
curl --request PATCH "$BASE_URL/daily-tasks/$DAILY_TASK_ID/status" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "status": "MOVED"
  }'
```

### TC-045 - Cap nhat status khong hop le

```bash
curl --request PATCH "$BASE_URL/daily-tasks/$DAILY_TASK_ID/status" \
  --header "Authorization: Bearer $TOKEN" \
  --header "Content-Type: application/json" \
  --data '{
    "status": "INVALID"
  }'
```
