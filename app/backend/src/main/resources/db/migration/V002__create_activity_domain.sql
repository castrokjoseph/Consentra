-- Consentra Database Migration V002
-- Activity Domain: activities, sub_activities, activity_tags

-- ============================================
-- ACTIVITIES TABLE
-- ============================================
CREATE TABLE activities (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    icon VARCHAR(100) DEFAULT 'activity',
    color VARCHAR(50) DEFAULT '#6366F1',
    category VARCHAR(100),
    goal_type VARCHAR(50) DEFAULT 'completion',
    target_duration_minutes INTEGER,
    target_frequency INTEGER DEFAULT 1,
    frequency_type VARCHAR(50) DEFAULT 'daily',
    recurrence_rule TEXT,
    is_archived BOOLEAN DEFAULT FALSE,
    is_public BOOLEAN DEFAULT FALSE,
    start_date DATE,
    end_date DATE,
    display_order INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_activities_user_id ON activities(user_id);
CREATE INDEX idx_activities_category ON activities(category);
CREATE INDEX idx_activities_deleted_at ON activities(deleted_at) WHERE deleted_at IS NULL;
CREATE INDEX idx_activities_user_active ON activities(user_id, is_archived) WHERE deleted_at IS NULL;

-- ============================================
-- SUB-ACTIVITIES TABLE
-- ============================================
CREATE TABLE sub_activities (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    activity_id UUID NOT NULL REFERENCES activities(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    icon VARCHAR(100),
    color VARCHAR(50),
    target_duration_minutes INTEGER,
    target_frequency INTEGER,
    display_order INTEGER DEFAULT 0,
    is_archived BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_sub_activities_activity_id ON sub_activities(activity_id);
CREATE INDEX idx_sub_activities_deleted_at ON sub_activities(deleted_at) WHERE deleted_at IS NULL;

-- ============================================
-- ACTIVITY TAGS TABLE
-- ============================================
CREATE TABLE activity_tags (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    color VARCHAR(50) DEFAULT '#6366F1',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_activity_tags_user_id ON activity_tags(user_id);
CREATE UNIQUE INDEX idx_activity_tags_user_name ON activity_tags(user_id, name);

-- ============================================
-- ACTIVITY TAG MAPPINGS TABLE (Many-to-Many)
-- ============================================
CREATE TABLE activity_tag_mappings (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    activity_id UUID NOT NULL REFERENCES activities(id) ON DELETE CASCADE,
    tag_id UUID NOT NULL REFERENCES activity_tags(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(activity_id, tag_id)
);

CREATE INDEX idx_activity_tag_mappings_activity ON activity_tag_mappings(activity_id);
CREATE INDEX idx_activity_tag_mappings_tag ON activity_tag_mappings(tag_id);

-- ============================================
-- TRIGGERS
-- ============================================
CREATE TRIGGER update_activities_updated_at
    BEFORE UPDATE ON activities
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_sub_activities_updated_at
    BEFORE UPDATE ON sub_activities
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
