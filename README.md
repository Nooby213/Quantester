# Quantester

개인용 투자 백테스팅 및 매수/매도 알림 웹앱 MVP입니다. 관심 종목을 등록하고, 일봉 가격 데이터를 조회하며, RSI/이동평균 조건으로 백테스트를 실행하고, 같은 조건을 알림 조건으로 저장할 수 있습니다.

## Stack

- Frontend: React, TypeScript, Vite, TanStack Query, Recharts, CSS
- Backend: Java 21, Spring Boot 3, Gradle, Spring Web, Spring Data JPA, QueryDSL, Flyway, Lombok, Validation
- Database: MS SQL Server
- Infra: Docker Compose

## Run With Docker Compose

```bash
git clone https://github.com/Nooby213/Quantester.git
cd Quantester
cp .env.example .env
docker compose up -d --build
```

- Frontend: http://localhost:5173
- Backend API: http://localhost:8080/api
- SQL Server: localhost:1433 / database `Quantester`

Compose가 `.env` 값을 읽어 `Quantester` 데이터베이스를 생성하고, Flyway가 시작 시 스키마를 만든 뒤 `TQQQ`, `QQQ`, `SPY`, `NVDA` 관심 종목과 `TQQQ`, `QQQ` 샘플 일봉 데이터를 seed로 넣습니다.

커밋하지 않는 파일과 값:

- `.env`
- `application-local.yml`
- 실제 DB 비밀번호
- `JWT_SECRET`
- API KEY
- 개인 로컬 설정

## Local Run

Backend:

```bash
cd backend
gradle bootRun
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

## API

- `GET /api/watchlist` 관심 종목 목록
- `POST /api/watchlist` 관심 종목 추가
- `DELETE /api/watchlist/{id}` 관심 종목 삭제
- `GET /api/prices?symbol=TQQQ&from=2026-01-01&to=2026-01-31` 기간별 일봉 조회
- `POST /api/prices` 일봉 수동 등록
- `GET /api/backtests` 백테스트 결과 목록
- `GET /api/backtests/{id}` 백테스트 결과 상세
- `POST /api/backtests` 백테스트 실행
- `GET /api/alerts/conditions` 알림 조건 목록
- `POST /api/alerts/conditions` 알림 조건 추가
- `DELETE /api/alerts/conditions/{id}` 알림 조건 비활성화
- `GET /api/alerts/history` 최근 알림 발생 이력

백테스트 실행 예시:

```json
{
  "symbol": "TQQQ",
  "startDate": "2026-01-02",
  "endDate": "2026-01-30",
  "initialCapital": 10000000,
  "feeRate": 0.0005,
  "buyCondition": {
    "type": "RSI",
    "operator": "LT",
    "period": 14,
    "threshold": 35
  },
  "sellCondition": {
    "type": "RSI",
    "operator": "GT",
    "period": 14,
    "threshold": 65
  }
}
```

## Architecture

Backend package structure follows Command/Query separation:

- `command`: write use cases
- `query`: read use cases
- `domain`: JPA entities and enums
- `repository`: Spring Data JPA and QueryDSL repositories
- `api`: controllers and DTOs
- `backtest.engine`: `BacktestEngine`, `IndicatorCalculator`
- `alert.scheduler`: daily alert evaluation scheduler

현재는 하나의 `DataSource`를 사용하지만 쓰기/조회 서비스 경계를 분리해 두었기 때문에 추후 `writeDataSource`와 `readDataSource`로 확장하기 쉽습니다. Controller에는 비즈니스 로직을 두지 않고 DTO와 Entity를 분리했습니다.

## Notes

- QueryDSL은 가격 기간 조회, 백테스트 결과 목록 조회, 알림 조건 조회에 사용합니다.
- SQL Server 예약어 충돌을 피하기 위해 `watchlist_items`, `backtest_trades`, `alert_history` 같은 명시적 테이블명을 사용합니다.
- 백테스트 계산은 백엔드 `BacktestEngine`에서 수행합니다.
- 실제 이메일/텔레그램 발송은 아직 없으며, MVP에서는 조건 충족 시 `alert_history`에만 저장합니다.
