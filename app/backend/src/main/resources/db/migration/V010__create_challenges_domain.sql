-- Consentra Database Migration V010
-- Challenges Domain: challenges, challenge_participants, challenge_leaderboards

-- ============================================
-- CHALLENGES TABLE
-- ============================================
CREATE TABLE challenges (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    creator_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    challenge_type VARCHAR(100) NOT NULL,
    category VARCHAR(100),
    activity_category VARCHAR(100),
    goal_type VARCHAR(50) NOT NULL,
    goal_value INTEGER NOT NULL,
    goal_unit VARCHAR(50),
    duration_days INTEGER NOT NULL,
    starts_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ends_at TIMESTAMP WITH TIME ZONE NOT NULL,
    max_participants INTEGER,
    is_public BOOLEAN DEFAULT TRUE,
    is_featured BOOLEAN DEFAULT FALSE,
    status VARCHAR(50) DEFAULT 'upcoming',
    join_code VARCHAR(20) UNIQUE,
    rules_json JSONB,
    prizes_json JSONB,
    image_url TEXT,
    participant_count INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_challenges_creator ON challenges(creator_user_id);
CREATE INDEX idx_challenges_status ON challenges(status);
CREATE INDEX idx_challenges_public ON challenges(is_public, status) WHERE is_public = TRUE;
CREATE INDEX idx_challenges_dates ON challenges(starts_at, ends_at);
CREATE INDEX idx_challenges_join_code ON challenges(join_code);

-- ============================================
-- CHALLENGE PARTICIPANTS TABLE
-- ============================================
CREATE TABLE challenge_participants (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    challenge_id UUID NOT NULL REFERENCES challenges(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status VARCHAR(50) DEFAULT 'active',
    current_progress INTEGER DEFAULT 0,
    completion_percentage DECIMAL(5,2) DEFAULT 0,
    rank INTEGER,
    joined_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE,
    dropped_at TIMESTAMP WITH TIME ZONE,
    UNIQUE(challenge_id, user_id)
);

CREATE INDEX idx_challenge_participants_challenge ON challenge_participants(challenge_id);
CREATE INDEX idx_challenge_participants_user ON challenge_participants(user_id);
CREATE INDEX idx_challenge_participants_rank ON challenge_participants(challenge_id, rank);
CREATE INDEX idx_challenge_participants_progress ON challenge_participants(challenge_id, current_progress DESC);

-- ============================================
-- CHALLENGE ACTIVITY LOGS TABLE
-- ============================================
CREATE TABLE challenge_activity_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    challenge_id UUID NOT NULL REFERENCES challenges(id) ON DELETE CASCADE,
    participant_id UUID NOT NULL REFERENCES challenge_participants(id) ON DELETE CASCADE,
    activity_log_id UUID REFERENCES activity_logs(id) ON DELETE SET NULL,
    progress_value INTEGER NOT NULL,
    logged_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_challenge_activity_logs_challenge ON challenge_activity_logs(challenge_id);
CREATE INDEX idx_challenge_activity_logs_participant ON challenge_activity_logs(participant_id);
CREATE INDEX idx_challenge_activity_logs_logged ON challenge_activity_logs(logged_at);

-- ============================================
-- TRIGGERS
-- ============================================
CREATE TRIGGER update_challenges_updated_at
    BEFORE UPDATE ON challenges
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
