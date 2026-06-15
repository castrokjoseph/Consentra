-- Consentra Database Migration V008
-- Verification Domain: verification_records, reputation_scores

-- ============================================
-- VERIFICATION RECORDS TABLE
-- ============================================
CREATE TABLE verification_records (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    activity_log_id UUID REFERENCES activity_logs(id) ON DELETE CASCADE,
    session_id UUID REFERENCES sessions(id) ON DELETE CASCADE,
    verification_type VARCHAR(100) NOT NULL,
    verification_source VARCHAR(100) NOT NULL,
    verification_status VARCHAR(50) DEFAULT 'pending',
    confidence_score DECIMAL(5,2),
    evidence_json JSONB,
    verified_by VARCHAR(100),
    verified_at TIMESTAMP WITH TIME ZONE,
    expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_verification_records_user_id ON verification_records(user_id);
CREATE INDEX idx_verification_records_activity_log ON verification_records(activity_log_id);
CREATE INDEX idx_verification_records_status ON verification_records(verification_status);
CREATE INDEX idx_verification_records_type ON verification_records(verification_type);

-- ============================================
-- REPUTATION SCORES TABLE
-- ============================================
CREATE TABLE reputation_scores (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    discipline_score DECIMAL(5,2) DEFAULT 0,
    reliability_score DECIMAL(5,2) DEFAULT 0,
    trust_score DECIMAL(5,2) DEFAULT 0,
    consistency_score DECIMAL(5,2) DEFAULT 0,
    overall_score DECIMAL(5,2) DEFAULT 0,
    total_verified_activities INTEGER DEFAULT 0,
    total_activities INTEGER DEFAULT 0,
    verification_rate DECIMAL(5,2) DEFAULT 0,
    score_breakdown JSONB,
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id)
);

CREATE INDEX idx_reputation_scores_user_id ON reputation_scores(user_id);
CREATE INDEX idx_reputation_scores_overall ON reputation_scores(overall_score DESC);
CREATE INDEX idx_reputation_scores_trust ON reputation_scores(trust_score DESC);

-- ============================================
-- TRIGGERS
-- ============================================
CREATE TRIGGER update_reputation_scores_updated_at
    BEFORE UPDATE ON reputation_scores
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
