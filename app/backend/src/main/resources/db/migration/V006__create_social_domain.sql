-- Consentra Database Migration V006
-- Social Domain: social_profiles, followers, badges, share_templates, shared_reports

-- ============================================
-- SOCIAL PROFILES TABLE
-- ============================================
CREATE TABLE social_profiles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    public_username VARCHAR(100) UNIQUE,
    tagline VARCHAR(255),
    consistency_rank VARCHAR(100),
    identity_archetype VARCHAR(100),
    total_followers INTEGER DEFAULT 0,
    total_following INTEGER DEFAULT 0,
    total_shares INTEGER DEFAULT 0,
    public_visibility BOOLEAN DEFAULT TRUE,
    show_streaks BOOLEAN DEFAULT TRUE,
    show_activities BOOLEAN DEFAULT TRUE,
    show_badges BOOLEAN DEFAULT TRUE,
    featured_activity_id UUID REFERENCES activities(id) ON DELETE SET NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id)
);

CREATE INDEX idx_social_profiles_user_id ON social_profiles(user_id);
CREATE INDEX idx_social_profiles_username ON social_profiles(public_username);

-- ============================================
-- FOLLOWERS TABLE
-- ============================================
CREATE TABLE followers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    follower_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    following_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(follower_user_id, following_user_id),
    CHECK (follower_user_id != following_user_id)
);

CREATE INDEX idx_followers_follower ON followers(follower_user_id);
CREATE INDEX idx_followers_following ON followers(following_user_id);

-- ============================================
-- BADGES TABLE
-- ============================================
CREATE TABLE badges (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    badge_name VARCHAR(255) NOT NULL UNIQUE,
    badge_type VARCHAR(100) NOT NULL,
    description TEXT,
    icon_url TEXT,
    requirement_type VARCHAR(100),
    requirement_value INTEGER,
    requirement_json JSONB,
    is_active BOOLEAN DEFAULT TRUE,
    display_order INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_badges_type ON badges(badge_type);
CREATE INDEX idx_badges_active ON badges(is_active) WHERE is_active = TRUE;

-- ============================================
-- USER BADGES TABLE
-- ============================================
CREATE TABLE user_badges (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    badge_id UUID NOT NULL REFERENCES badges(id) ON DELETE CASCADE,
    activity_id UUID REFERENCES activities(id) ON DELETE SET NULL,
    earned_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_featured BOOLEAN DEFAULT FALSE,
    UNIQUE(user_id, badge_id, activity_id)
);

CREATE INDEX idx_user_badges_user_id ON user_badges(user_id);
CREATE INDEX idx_user_badges_badge_id ON user_badges(badge_id);
CREATE INDEX idx_user_badges_earned ON user_badges(earned_at DESC);

-- ============================================
-- SHARE TEMPLATES TABLE
-- ============================================
CREATE TABLE share_templates (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    template_type VARCHAR(100) NOT NULL,
    category VARCHAR(100),
    preview_image_url TEXT,
    configuration_json JSONB NOT NULL,
    is_premium BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    display_order INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_share_templates_type ON share_templates(template_type);
CREATE INDEX idx_share_templates_active ON share_templates(is_active) WHERE is_active = TRUE;

-- ============================================
-- SHARED REPORTS TABLE
-- ============================================
CREATE TABLE shared_reports (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    template_id UUID REFERENCES share_templates(id) ON DELETE SET NULL,
    activity_id UUID REFERENCES activities(id) ON DELETE SET NULL,
    report_type VARCHAR(100) NOT NULL,
    title VARCHAR(255),
    image_url TEXT,
    share_data JSONB,
    visibility VARCHAR(50) DEFAULT 'public',
    view_count INTEGER DEFAULT 0,
    share_token VARCHAR(100) UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE,
    shared_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_shared_reports_user_id ON shared_reports(user_id);
CREATE INDEX idx_shared_reports_token ON shared_reports(share_token);
CREATE INDEX idx_shared_reports_shared_at ON shared_reports(shared_at DESC);

-- ============================================
-- TRIGGERS
-- ============================================
CREATE TRIGGER update_social_profiles_updated_at
    BEFORE UPDATE ON social_profiles
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
