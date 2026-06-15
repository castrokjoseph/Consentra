-- Consentra Database Migration V009
-- Integration Domain: connected_integrations, imported_calendar_events, wearable_devices, health_metrics

-- ============================================
-- CONNECTED INTEGRATIONS TABLE
-- ============================================
CREATE TABLE connected_integrations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    integration_type VARCHAR(100) NOT NULL,
    provider VARCHAR(100) NOT NULL,
    external_user_id VARCHAR(255),
    access_token TEXT,
    refresh_token TEXT,
    token_expiry TIMESTAMP WITH TIME ZONE,
    scopes TEXT[],
    is_active BOOLEAN DEFAULT TRUE,
    last_synced_at TIMESTAMP WITH TIME ZONE,
    sync_status VARCHAR(50) DEFAULT 'idle',
    error_message TEXT,
    metadata_json JSONB,
    connected_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    disconnected_at TIMESTAMP WITH TIME ZONE,
    UNIQUE(user_id, integration_type, provider)
);

CREATE INDEX idx_connected_integrations_user_id ON connected_integrations(user_id);
CREATE INDEX idx_connected_integrations_type ON connected_integrations(integration_type);
CREATE INDEX idx_connected_integrations_active ON connected_integrations(user_id, is_active) WHERE is_active = TRUE;

-- ============================================
-- IMPORTED CALENDAR EVENTS TABLE
-- ============================================
CREATE TABLE imported_calendar_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    integration_id UUID REFERENCES connected_integrations(id) ON DELETE CASCADE,
    external_event_id VARCHAR(255) NOT NULL,
    title VARCHAR(255),
    description TEXT,
    location TEXT,
    starts_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ends_at TIMESTAMP WITH TIME ZONE,
    is_all_day BOOLEAN DEFAULT FALSE,
    recurrence_rule TEXT,
    provider VARCHAR(100) NOT NULL,
    calendar_id VARCHAR(255),
    calendar_name VARCHAR(255),
    linked_activity_id UUID REFERENCES activities(id) ON DELETE SET NULL,
    linked_reminder_id UUID REFERENCES reminders(id) ON DELETE SET NULL,
    synced_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, provider, external_event_id)
);

CREATE INDEX idx_imported_calendar_events_user_id ON imported_calendar_events(user_id);
CREATE INDEX idx_imported_calendar_events_starts ON imported_calendar_events(starts_at);
CREATE INDEX idx_imported_calendar_events_user_date ON imported_calendar_events(user_id, starts_at);

-- ============================================
-- WEARABLE DEVICES TABLE
-- ============================================
CREATE TABLE wearable_devices (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    integration_id UUID REFERENCES connected_integrations(id) ON DELETE CASCADE,
    device_name VARCHAR(255),
    device_type VARCHAR(100) NOT NULL,
    device_model VARCHAR(255),
    provider VARCHAR(100) NOT NULL,
    external_device_id VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    battery_level INTEGER,
    firmware_version VARCHAR(100),
    last_synced_at TIMESTAMP WITH TIME ZONE,
    connected_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, provider, external_device_id)
);

CREATE INDEX idx_wearable_devices_user_id ON wearable_devices(user_id);
CREATE INDEX idx_wearable_devices_active ON wearable_devices(user_id, is_active) WHERE is_active = TRUE;

-- ============================================
-- HEALTH METRICS TABLE
-- ============================================
CREATE TABLE health_metrics (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    device_id UUID REFERENCES wearable_devices(id) ON DELETE SET NULL,
    metric_type VARCHAR(100) NOT NULL,
    metric_value DECIMAL(12,4) NOT NULL,
    unit VARCHAR(50),
    recorded_at TIMESTAMP WITH TIME ZONE NOT NULL,
    source VARCHAR(100) NOT NULL,
    provider VARCHAR(100),
    is_manual BOOLEAN DEFAULT FALSE,
    metadata_json JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_health_metrics_user_id ON health_metrics(user_id);
CREATE INDEX idx_health_metrics_type ON health_metrics(metric_type);
CREATE INDEX idx_health_metrics_recorded ON health_metrics(recorded_at);
CREATE INDEX idx_health_metrics_user_type_date ON health_metrics(user_id, metric_type, recorded_at);

-- Partition suggestion: Consider partitioning health_metrics by recorded_at (monthly)
-- for better performance at scale
