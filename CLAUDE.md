# Recipe Search App — CLAUDE.md

## プロジェクト概要

Claude APIを活用したレシピ検索Webアプリケーション。
フロントエンドはVue.js、バックエンドはJava (Spring Boot) + Oracle DB で構成。
Docker により複数環境（開発・本番）でそのまま起動できる。
GitHub Actions によるCI/CDで、コミット後に自動デプロイが走る。

---

## アーキテクチャ

```
recipe-search-app/
├── CLAUDE.md
├── docker-compose.yml          # 開発環境
├── docker-compose.prod.yml     # 本番環境
├── .github/
│   └── workflows/
│       ├── frontend-ci.yml     # Vue lint + test
│       ├── backend-ci.yml      # Java build + JUnit
│       └── deploy.yml          # 本番自動デプロイ
├── frontend/                   # Vue 3 + Vite
└── backend/                    # Spring Boot 3 + Java 21
```

### 技術スタック

| レイヤー       | 技術                                                          |
|--------------|---------------------------------------------------------------|
| Frontend     | Vue 3, Vite, Vue Router, Pinia                                |
| Linter       | ESLint (eslint-plugin-vue, @vue/eslint-config-prettier)       |
| Test (FE)    | Vitest + @vue/test-utils                                      |
| Backend      | Java 21, Spring Boot 3, Spring Data JPA                       |
| DB           | Oracle Database 21c XE                                        |
| Test (BE)    | JUnit 5, Mockito, Spring Boot Test                            |
| AI           | Anthropic Claude API (claude-sonnet-4-6)                      |
| Container    | Docker, Docker Compose                                        |
| CI/CD        | GitHub Actions                                                |

---

## 機能要件

### 検索機能
1. **キーワード完全一致検索** — レシピタイトルに対して完全一致
2. **食材検索** — カンマ区切りで複数食材を指定（AND検索）
3. **カテゴリ検索** — マスタテーブルのカテゴリIDで絞り込み

### 検索結果表示
- 1ページ10件表示（ページネーション付き）
- 各カードにレシピタイトル + レシピ画像を表示
- カードクリックで詳細ページを**別タブ**で開く

### 詳細ページ
- レシピタイトル
- レシピ画像
- カテゴリ名（マスタから取得）
- 所要時間
- 難易度名（マスタから取得）
- 材料リスト
- 作り方（ステップ形式）

### お気に入り機能
- レシピをお気に入り登録・解除
- お気に入り一覧ページ

### フィルタリング
- 所要時間（例：30分以内、1時間以内）
- 難易度（マスタテーブルの difficulty_id で指定）
- カテゴリ（マスタテーブルの category_id で指定）

### Claude API連携
- バックエンドからClaude APIを呼び出しレシピデータを生成・取得
- 生成されたレシピはOracle DBにキャッシュ保存
- 同じ条件の検索は2回目以降DBから返す（コスト最適化）

---

## データモデル

### テーブル結合方針
- 各テーブルのPKは `テーブル名_id` 形式で統一（例：`recipe_id`, `ingredient_id`）
- 子テーブルは `recipe_id` を外部キーとして `recipes` テーブルと結合
- `category` / `difficulty` はマスタテーブルを用意し、数値IDで管理
  - コード（数値）に実際の名称が紐づく構造
  - アプリ側はIDで扱い、表示時にマスタから名称を引く

---

### categories マスタテーブル
```sql
CREATE TABLE categories (
    category_id  NUMBER        PRIMARY KEY,
    name         VARCHAR2(50)  NOT NULL
);

-- 初期データ
INSERT INTO categories VALUES (1, '和食');
INSERT INTO categories VALUES (2, '洋食');
INSERT INTO categories VALUES (3, '中華');
INSERT INTO categories VALUES (4, 'デザート');
INSERT INTO categories VALUES (5, 'その他');
```

### difficulties マスタテーブル
```sql
CREATE TABLE difficulties (
    difficulty_id  NUMBER        PRIMARY KEY,
    name           VARCHAR2(50)  NOT NULL
);

-- 初期データ
INSERT INTO difficulties VALUES (1, '初級');
INSERT INTO difficulties VALUES (2, '中級');
INSERT INTO difficulties VALUES (3, '上級');
```

### recipes テーブル
```sql
CREATE TABLE recipes (
    recipe_id    NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title        VARCHAR2(200)  NOT NULL,
    category_id  NUMBER         NOT NULL REFERENCES categories(category_id),
    difficulty_id NUMBER        NOT NULL REFERENCES difficulties(difficulty_id),
    duration_min NUMBER(4)      NOT NULL,
    image_url    VARCHAR2(500),
    description  CLOB,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### recipe_ingredients テーブル
```sql
CREATE TABLE recipe_ingredients (
    ingredient_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipe_id     NUMBER         NOT NULL REFERENCES recipes(recipe_id) ON DELETE CASCADE,
    name          VARCHAR2(100)  NOT NULL,
    amount        VARCHAR2(100)
);
```

### recipe_steps テーブル
```sql
CREATE TABLE recipe_steps (
    step_id      NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipe_id    NUMBER  NOT NULL REFERENCES recipes(recipe_id) ON DELETE CASCADE,
    step_order   NUMBER(3) NOT NULL,
    description  CLOB      NOT NULL
);
```

### favorites テーブル
```sql
CREATE TABLE favorites (
    favorite_id  NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipe_id    NUMBER         NOT NULL REFERENCES recipes(recipe_id) ON DELETE CASCADE,
    user_session VARCHAR2(100)  NOT NULL,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(recipe_id, user_session)
);
```

### ER図（テキスト）
```
categories ──────────┐
  category_id (PK)   │
  name               ├──── recipes
  display_order      │       recipe_id (PK)
                     │       category_id  (FK → categories)
difficulties ────────┘       difficulty_id (FK → difficulties)
  difficulty_id (PK)          title
  name                        duration_min
  display_order               image_url
                              description
                              created_at
                                │
              ┌─────────────────┼──────────────────┐
              │                 │                  │
   recipe_ingredients     recipe_steps         favorites
     ingredient_id (PK)    step_id (PK)         favorite_id (PK)
     recipe_id (FK)        recipe_id (FK)        recipe_id (FK)
     name                  step_order            user_session
     amount                description           created_at
```

---

## APIエンドポイント設計

### レシピ検索
```
GET /api/recipes/search
  ?keyword=唐揚げ           # キーワード完全一致
  &ingredients=鶏肉,醤油    # 食材（カンマ区切り）
  &categoryId=1             # カテゴリID（マスタ）
  &maxDuration=30           # 所要時間フィルタ（分）
  &difficultyId=1           # 難易度ID（マスタ）
  &page=0                   # ページ番号（0始まり）
  &size=10                  # 1ページ件数（固定10）
```

### レシピ詳細
```
GET /api/recipes/{recipeId}
```

### マスタ取得
```
GET /api/master/categories    # カテゴリ一覧
GET /api/master/difficulties  # 難易度一覧
```

### お気に入り
```
GET    /api/favorites?sessionId=xxx
POST   /api/favorites          body: { recipeId, sessionId }
DELETE /api/favorites/{favoriteId}
```

### ヘルスチェック
```
GET /api/health
```

---

## コーディング規約

### 全般
- コミットメッセージは `feat:`, `fix:`, `test:`, `chore:`, `docs:` プレフィックスを付ける
- 環境依存の設定は必ず環境変数 or `.env` ファイルで管理
- シークレット（APIキー等）は絶対にコードにハードコードしない

### Frontend (Vue)
- Vue 3 Composition API (`<script setup>`) を使用
- コンポーネント名はPascalCase（例：`RecipeCard.vue`）
- ファイル命名：コンポーネントはPascalCase、その他はcamelCase
- ESLintルール：`eslint:recommended` + `plugin:vue/vue3-recommended` + Prettier
- テスト：コンポーネントごとに `__tests__` ディレクトリ内に `.spec.js` を作成
- テストカバレッジ目標：80%以上
- API呼び出しは `src/api/` 配下に集約（コンポーネントに直書き禁止）

### Backend (Java)
- パッケージ構成：`com.example.recipe`
  ```
  controller/   REST APIコントローラ
  service/      ビジネスロジック
  repository/   Spring Data JPAリポジトリ
  entity/       JPAエンティティ
  dto/          リクエスト/レスポンスDTO
  client/       Claude APIクライアント
  config/       設定クラス
  exception/    カスタム例外
  ```
- コントローラはリクエスト受付のみ（ロジックはServiceに書く）
- テスト：Serviceはモックを使ったユニットテスト、Controllerは `@WebMvcTest`
- JUnit 5 + Mockito を使用
- テストカバレッジ目標：80%以上

---

## 環境変数

### バックエンド
```env
CLAUDE_API_KEY=sk-ant-...
ORACLE_URL=jdbc:oracle:thin:@oracle:1521/XEPDB1
ORACLE_USER=recipe_user
ORACLE_PASSWORD=secret
SPRING_PROFILES_ACTIVE=dev   # dev / prod
```

### フロントエンド
```env
VITE_API_BASE_URL=http://localhost:8080
```

---

## Docker構成

- `docker-compose.yml` — ローカル開発用（ホットリロード有効）
- `docker-compose.prod.yml` — 本番用（最適化ビルド）
- サービス構成：
  - `frontend` (Vue / Nginx)
  - `backend` (Spring Boot)
  - `oracle` (Oracle 21c XE)

---

## CI/CDフロー（GitHub Actions）

### トリガー
- `main` ブランチへのpush → 本番デプロイ
- PRへのpush → lint + test のみ

### パイプライン

```
push to main
  ├── frontend-ci: ESLint → Vitest → build
  ├── backend-ci:  checkstyle → JUnit → build JAR
  └── deploy: (両CIが成功した場合)
        ├── Docker image build & push (GHCR)
        └── サーバー上で docker-compose pull & up -d
```

---

## 実装優先順位

1. プロジェクト雛形・Docker環境構築
2. バックエンド基盤（Spring Boot + Oracle接続 + ヘルスチェック）
3. Claude API連携・レシピ生成ロジック
4. レシピ検索API実装（マスタテーブル含む）
5. フロントエンド基盤（Vue Router + Pinia + ESLint設定）
6. マスタデータ取得・検索UI実装
7. 詳細ページ実装
8. お気に入り機能実装
9. フィルタリング実装
10. GitHub Actions CI/CD構築
11. 本番Dockerコンポーズ整備
12. テストカバレッジ80%達成
