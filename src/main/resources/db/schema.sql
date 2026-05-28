-- ===================================================
-- CloudTuku Database Schema
-- PostgreSQL 16 + PostGIS
-- ===================================================


-- Enable extensions
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS pg_trgm;
CREATE EXTENSION IF NOT EXISTS vector;  -- PGVector for Phase 2 RAG

-- ===================================================
-- USERS
-- ===================================================
CREATE TABLE t_user (
    id              BIGSERIAL PRIMARY KEY,
    open_id         VARCHAR(128) UNIQUE,          -- WeChat openid
    phone           VARCHAR(20) UNIQUE,
    nickname        VARCHAR(64),
    avatar_url      VARCHAR(512),
    travel_style    JSONB DEFAULT '{}',           -- persistent preferences
    created_at      TIMESTAMPTZ DEFAULT now(),
    updated_at      TIMESTAMPTZ DEFAULT now(),
    deleted         BOOLEAN DEFAULT false
);

-- ===================================================
-- PREFERENCE FORMS
-- ===================================================
CREATE TABLE t_preference (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT REFERENCES t_user(id),
    destination     VARCHAR(128) NOT NULL,        -- e.g., "云南大理"
    city_code       VARCHAR(12),                  -- Amap adcode
    start_date      DATE,
    end_date        DATE,
    budget_level    VARCHAR(16),                  -- ECONOMY, STANDARD, LUXURY
    pace            VARCHAR(16),                  -- RELAXED, MODERATE, INTENSIVE
    travel_style    JSONB,                         -- {interests:[], avoid:[], mustSee:[]}
    companions      VARCHAR(16),                  -- SOLO, COUPLE, FAMILY_KIDS, FAMILY_ELDERS
    transport       VARCHAR(16),                  -- CAR, PUBLIC, MIXED
    special_reqs    TEXT,
    status          VARCHAR(16) DEFAULT 'DRAFT',  -- DRAFT, SUBMITTED, PROCESSING, COMPLETED, FAILED
    created_at      TIMESTAMPTZ DEFAULT now(),
    deleted         BOOLEAN DEFAULT false
);
CREATE INDEX idx_preference_user ON t_preference(user_id, created_at DESC);

-- ===================================================
-- ATTRACTION KNOWLEDGE BASE
-- ===================================================
CREATE TABLE t_attraction (
    id              BIGSERIAL PRIMARY KEY,
    amap_poi_id     VARCHAR(64) UNIQUE,           -- Amap POI ID
    name            VARCHAR(256) NOT NULL,
    name_en         VARCHAR(256),
    category        VARCHAR(32),                   -- SCENIC_SPOT, MUSEUM, PARK, TEMPLE, SHOPPING
    level           VARCHAR(8),                    -- 5A, 4A, 3A
    province        VARCHAR(32),
    city            VARCHAR(64),
    district        VARCHAR(64),
    latitude        DOUBLE PRECISION,
    longitude       DOUBLE PRECISION,             -- GCJ-02 coordinate
    address         VARCHAR(512),
    phone           VARCHAR(32),
    website         VARCHAR(512),                 -- Official website
    ticket_url      VARCHAR(1024),                -- Ticket purchase link
    ticket_price    DECIMAL(10,2),
    opening_hours   VARCHAR(256),
    suggested_duration INTEGER,                   -- minutes
    description     TEXT,
    highlights      TEXT[],                        -- Array of key highlights
    tips            TEXT,
    best_season     VARCHAR(64),
    tags            TEXT[],                        -- [photography, history, family-friendly]
    data_source     VARCHAR(32),                   -- AMAP, GOV_OPEN_DATA, MANUAL
    image_urls      TEXT[],                        -- Cached cover images
    metadata        JSONB,
    created_at      TIMESTAMPTZ DEFAULT now(),
    updated_at      TIMESTAMPTZ DEFAULT now(),
    deleted         BOOLEAN DEFAULT false
);
CREATE INDEX idx_attraction_city ON t_attraction(city);
CREATE INDEX idx_attraction_category ON t_attraction(category);
CREATE INDEX idx_attraction_location ON t_attraction USING GIST (
    ST_SetSRID(ST_MakePoint(longitude, latitude), 4326)
);
CREATE INDEX idx_attraction_name_trgm ON t_attraction USING GIN (name gin_trgm_ops);

-- ===================================================
-- ITINERARY PLANS
-- ===================================================
CREATE TABLE t_itinerary (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT REFERENCES t_user(id),
    preference_id   BIGINT REFERENCES t_preference(id),
    title           VARCHAR(256),                 -- "5-Day Yunnan Dali-Lijiang Cultural Journey"
    destination     VARCHAR(128),
    start_date      DATE,
    end_date        DATE,
    budget_estimate DECIMAL(12,2),
    weather_summary JSONB,                        -- Cached weather data
    plan_json       JSONB NOT NULL,               -- Full structured itinerary JSON
    html_url        VARCHAR(1024),                -- OSS URL for HTML
    pdf_url         VARCHAR(1024),                -- OSS URL for PDF
    cover_image_url VARCHAR(1024),
    ai_model_used   VARCHAR(64),
    ai_tokens_used  INTEGER,
    generation_time_ms INTEGER,
    rating          INTEGER CHECK (rating BETWEEN 1 AND 5),
    is_public       BOOLEAN DEFAULT false,
    view_count      BIGINT DEFAULT 0,
    status          VARCHAR(16) DEFAULT 'DRAFT',  -- DRAFT, GENERATING, COMPLETED, FAILED
    error_message   TEXT,
    created_at      TIMESTAMPTZ DEFAULT now(),
    updated_at      TIMESTAMPTZ DEFAULT now(),
    deleted         BOOLEAN DEFAULT false
);
CREATE INDEX idx_itinerary_user ON t_itinerary(user_id, created_at DESC);
CREATE INDEX idx_itinerary_public ON t_itinerary(is_public, created_at DESC) WHERE is_public = true;
CREATE INDEX idx_itinerary_plan ON t_itinerary USING GIN (plan_json);

-- ===================================================
-- ITINERARY DAYS
-- ===================================================
CREATE TABLE t_itinerary_day (
    id              BIGSERIAL PRIMARY KEY,
    itinerary_id    BIGINT REFERENCES t_itinerary(id) ON DELETE CASCADE,
    day_number      INTEGER NOT NULL,
    date            DATE,
    theme           VARCHAR(128),
    weather         JSONB,
    UNIQUE(itinerary_id, day_number)
);

-- ===================================================
-- ITINERARY STOPS
-- ===================================================
CREATE TABLE t_itinerary_stop (
    id              BIGSERIAL PRIMARY KEY,
    day_id          BIGINT REFERENCES t_itinerary_day(id) ON DELETE CASCADE,
    attraction_id   BIGINT REFERENCES t_attraction(id),
    stop_order      INTEGER NOT NULL,
    stop_type       VARCHAR(16),                  -- ATTRACTION, RESTAURANT, HOTEL, TRANSPORT, ACTIVITY
    start_time      TIME,
    end_time        TIME,
    duration_min    INTEGER,
    notes           TEXT,
    transport_mode  VARCHAR(16),                  -- WALK, DRIVE, BUS, SUBWAY, TAXI
    estimated_cost  DECIMAL(10,2),
    route_json      JSONB,                        -- Amap route response cached
    UNIQUE(day_id, stop_order)
);

-- ===================================================
-- GENERATED ASSETS
-- ===================================================
CREATE TABLE t_generated_asset (
    id              BIGSERIAL PRIMARY KEY,
    itinerary_id    BIGINT REFERENCES t_itinerary(id),
    asset_type      VARCHAR(32),                  -- COVER_IMAGE, DAY_HEADER, ROUTE_MAP, WEATHER_CHART
    url             VARCHAR(1024),
    metadata        JSONB,
    created_at      TIMESTAMPTZ DEFAULT now()
);

-- ===================================================
-- API CALL LOGS (cost tracking)
-- ===================================================
CREATE TABLE t_api_call_log (
    id              BIGSERIAL PRIMARY KEY,
    provider        VARCHAR(32),                  -- AMAP, QWEATHER, PEXELS, DEEPSEEK, QWEN
    endpoint        VARCHAR(256),
    request_hash    VARCHAR(64),                  -- SHA256 for dedup
    response_code   INTEGER,
    latency_ms      INTEGER,
    cost_cny        DECIMAL(10,6),
    created_at      TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_api_call_created ON t_api_call_log(provider, created_at DESC);

-- ===================================================
-- FAVORITES
-- ===================================================
CREATE TABLE t_favorite (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES t_user(id),
    itinerary_id    BIGINT NOT NULL REFERENCES t_itinerary(id),
    created_at      TIMESTAMPTZ DEFAULT now(),
    UNIQUE(user_id, itinerary_id)
);
CREATE INDEX idx_favorite_user ON t_favorite(user_id);
CREATE INDEX idx_favorite_itinerary ON t_favorite(itinerary_id);


