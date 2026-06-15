-- Consentra Database Migration V005
-- Analytics Domain: consistency_scores, weekly_summaries, monthly_summaries

-- ============================================
-- CONSISTENCY SCORES TABLE
-- ============================================
CREATE TABLE consistency_scores (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    activity_id UUID REFERENCES activities(id) ON DELETE CASCADE,
    score DECIMAL(5,2) NOT NULL DEFAULT 0,
    calculation_period VARCHAR(50) NOT NULL,
    period_start_date DATE NOT NULL,
    period_end_date DATE NOT NULL,
    total_expected INTEGER DEFAULT 0,
    total_completed INTEGER DEFAULT 0,
    metadata JSONB,
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_consistency_scores_user_id ON consistency_scores(user_id);
CREATE INDEX idx_consistency_scores_activity_id ON consistency_scores(activity_id);
CREATE INDEX idx_consistency_scores_period ON consistency_scores(calculation_period, period_start_date);
CREATE INDEX idx_consistency_scores_user_period ON consistency_scores(user_id, calculation_period, period_start_date);

-- ============================================
-- WEEKLY SUMMARIES TABLE
-- ============================================
CREATE TABLE weekly_summaries (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    week_start_date DATE NOT NULL,
    week_end_date DATE NOT NULL,
    year INTEGER NOT NULL,
    week_number INTEGER NOT NULL,
    total_activities_completed INTEGER DEFAULT 0,
    total_activities_expected INTEGER DEFAULT 0,
    total_focus_minutes INTEGER DEFAULT 0,
    total_sessions INTEGER DEFAULT 0,
    consistency_score DECIMAL(5,2) DEFAULT 0,
    top_activity_id UUID REFERENCES activities(id) ON DELETE SET NULL,
    streaks_maintained INTEGER DEFAULT 0,
    streaks_broken INTEGER DEFAULT 0,
    summary_json JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, week_start_date)
);

CREATE INDEX idx_weekly_summaries_user_id ON weekly_summaries(user_id);
CREATE INDEX idx_weekly_summaries_week ON weekly_summaries(year, week_number);
CREATE INDEX idx_weekly_summaries_user_week ON weekly_summaries(user_id, week_start_date DESC);

-- ============================================
-- MONTHLY SUMMARIES TABLE
-- ============================================
CREATE TABLE monthly_summaries (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    month INTEGER NOT NULL CHECK (month >= 1 AND month <= 12),
    year INTEGER NOT NULL,
    month_start_date DATE NOT NULL,
    month_end_date DATE NOT NULL,
    total_activities_completed INTEGER DEFAULT 0,
    total_activities_expected INTEGER DEFAULT 0,
    total_focus_minutes INTEGER DEFAULT 0,
    total_sessions INTEGER DEFAULT 0,
    consistency_score DECIMAL(5,2) DEFAULT 0,
    best_streak INTEGER DEFAULT 0,
    most_consistent_activity_id UUID REFERENCES activities(id) ON DELETE SET NULL,
    summary_json JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, year, month)
);

CREATE INDEX idx_monthly_summaries_user_id ON monthly_summaries(user_id);
CREATE INDEX idx_monthly_summaries_period ON monthly_summaries(year, month);
CREATE INDEX idx_monthly_summaries_user_period ON monthly_summaries(user_id, year DESC, month DESC);
