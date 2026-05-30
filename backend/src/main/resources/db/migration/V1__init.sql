-- ============================================================
-- V1__init.sql  カテゴリ・難易度マスタ + レシピ関連テーブル
-- ============================================================

-- マスタ: カテゴリ
CREATE TABLE categories (
    category_id  NUMBER        PRIMARY KEY,
    name         VARCHAR2(50)  NOT NULL
);

-- マスタ: 難易度
CREATE TABLE difficulties (
    difficulty_id  NUMBER        PRIMARY KEY,
    name           VARCHAR2(50)  NOT NULL
);

-- レシピ本体
CREATE TABLE recipes (
    recipe_id     NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title         VARCHAR2(200)  NOT NULL,
    category_id   NUMBER         NOT NULL,
    difficulty_id NUMBER         NOT NULL,
    duration_min  NUMBER(4)      NOT NULL,
    image_url     VARCHAR2(500),
    description   CLOB,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_recipe_category   FOREIGN KEY (category_id)   REFERENCES categories(category_id),
    CONSTRAINT fk_recipe_difficulty FOREIGN KEY (difficulty_id) REFERENCES difficulties(difficulty_id)
);

-- 食材
CREATE TABLE recipe_ingredients (
    ingredient_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipe_id     NUMBER         NOT NULL,
    name          VARCHAR2(100)  NOT NULL,
    amount        VARCHAR2(100),
    CONSTRAINT fk_ingredient_recipe FOREIGN KEY (recipe_id) REFERENCES recipes(recipe_id) ON DELETE CASCADE
);

-- 手順
CREATE TABLE recipe_steps (
    step_id      NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipe_id    NUMBER    NOT NULL,
    step_order   NUMBER(3) NOT NULL,
    description  CLOB      NOT NULL,
    CONSTRAINT fk_step_recipe FOREIGN KEY (recipe_id) REFERENCES recipes(recipe_id) ON DELETE CASCADE
);

-- お気に入り
CREATE TABLE favorites (
    favorite_id  NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipe_id    NUMBER         NOT NULL,
    user_session VARCHAR2(100)  NOT NULL,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_favorite_recipe FOREIGN KEY (recipe_id) REFERENCES recipes(recipe_id) ON DELETE CASCADE,
    CONSTRAINT uq_favorite UNIQUE (recipe_id, user_session)
);

-- インデックス
CREATE INDEX idx_recipes_category   ON recipes(category_id);
CREATE INDEX idx_recipes_difficulty ON recipes(difficulty_id);
CREATE INDEX idx_ingredients_recipe ON recipe_ingredients(recipe_id);
CREATE INDEX idx_steps_recipe       ON recipe_steps(recipe_id);
CREATE INDEX idx_favorites_session  ON favorites(user_session);

-- ============================================================
-- 初期マスタデータ
-- ============================================================
INSERT INTO categories VALUES (1, '和食');
INSERT INTO categories VALUES (2, '洋食');
INSERT INTO categories VALUES (3, '中華');
INSERT INTO categories VALUES (4, 'デザート');
INSERT INTO categories VALUES (5, 'その他');

INSERT INTO difficulties VALUES (1, '初級');
INSERT INTO difficulties VALUES (2, '中級');
INSERT INTO difficulties VALUES (3, '上級');

COMMIT;
