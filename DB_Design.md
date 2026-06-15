# Consentra — PostgreSQL Database Design & Schema Architecture

---

# Overview

This document defines the database architecture and schema design for Consentra.

The database is designed using:
- PostgreSQL
- relational architecture
- modular domain separation
- scalable entity design
- analytics-ready structures
- and future AI/social extensibility.

The schema supports:
- activity tracking,
- reminders,
- analytics,
- social systems,
- AI insights,
- wearable integrations,
- and verification systems.

---

# Database Design Philosophy

The database architecture follows these principles:

- Modular domain separation
- Relational consistency
- Scalable schema evolution
- Analytics-ready structures
- Auditability
- Historical tracking
- Soft deletion support
- Offline synchronization support
- Future AI extensibility

---

# Primary Domains

The database is divided into major domains:

| Domain | Purpose |
|---|---|
| User Domain | Users, authentication, preferences |
| Activity Domain | Habits, routines, subactivities |
| Tracking Domain | Logs, sessions, completion history |
| Reminder Domain | Notifications & schedules |
| Analytics Domain | Streaks & summaries |
| Social Domain | Sharing & profiles |
| AI Domain | Insights & recommendations |
| Verification Domain | Trust & validation |
| Integration Domain | External systems |
| Device Domain | Wearables & notifications |

---

# Naming Conventions

---

# Table Naming
- snake_case
- pluralized table names

Examples:
- users
- activities
- reminders
- activity_logs

---

# Column Naming
- snake_case

Examples:
- created_at
- updated_at
- activity_id

---

# Primary Keys

All tables should use:

id UUID PRIMARY KEY

---

# Timestamp Standards

All tables should contain:

created_at TIMESTAMP
updated_at TIMESTAMP

Optional:
deleted_at TIMESTAMP

---

# Common Audit Columns

Recommended standard columns:

| Column | Purpose |
|---|---|
| created_at | creation timestamp |
| updated_at | modification timestamp |
| deleted_at | soft delete |
| created_by | audit support |
| updated_by | audit support |

---

# USER DOMAIN

---

# users

Purpose:
Main user table

| Column | Type |
|---|---|
| id | UUID |
| username | VARCHAR(50) |
| email | VARCHAR(255) |
| password_hash | TEXT |
| full_name | VARCHAR(255) |
| profile_image_url | TEXT |
| bio | TEXT |
| timezone | VARCHAR(100) |
| language | VARCHAR(20) |
| onboarding_completed | BOOLEAN |
| is_public_profile | BOOLEAN |
| is_verified | BOOLEAN |
| account_status | VARCHAR(50) |
| created_at | TIMESTAMP |
| updated_at | TIMESTAMP |
| deleted_at | TIMESTAMP |

Indexes:
- email
- username

---

# user_settings

Purpose:
User preferences & personalization

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| theme | VARCHAR(50) |
| notification_enabled | BOOLEAN |
| reminder_sound | VARCHAR(100) |
| weekly_report_enabled | BOOLEAN |
| ai_insights_enabled | BOOLEAN |
| public_activity_default | BOOLEAN |
| hydration_goal_ml | INTEGER |
| daily_focus_goal_minutes | INTEGER |
| created_at | TIMESTAMP |
| updated_at | TIMESTAMP |

---

# user_devices

Purpose:
Push notification & device management

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| device_type | VARCHAR(50) |
| device_token | TEXT |
| platform | VARCHAR(50) |
| app_version | VARCHAR(50) |
| last_active_at | TIMESTAMP |
| created_at | TIMESTAMP |

---

# ACTIVITY DOMAIN

---

# activities

Purpose:
Main recurring activities

Examples:
- Gym
- Reading
- Meditation

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| title | VARCHAR(255) |
| description | TEXT |
| icon | VARCHAR(100) |
| color | VARCHAR(50) |
| category | VARCHAR(100) |
| goal_type | VARCHAR(50) |
| target_duration_minutes | INTEGER |
| target_frequency | INTEGER |
| frequency_type | VARCHAR(50) |
| recurrence_rule | TEXT |
| is_archived | BOOLEAN |
| is_public | BOOLEAN |
| start_date | DATE |
| end_date | DATE |
| created_at | TIMESTAMP |
| updated_at | TIMESTAMP |
| deleted_at | TIMESTAMP |

Indexes:
- user_id
- category

---

# sub_activities

Purpose:
Nested activity tracking

Examples:
- Chest Day
- Cardio
- Stretching

| Column | Type |
|---|---|
| id | UUID |
| activity_id | UUID |
| title | VARCHAR(255) |
| description | TEXT |
| target_duration_minutes | INTEGER |
| target_frequency | INTEGER |
| display_order | INTEGER |
| created_at | TIMESTAMP |
| updated_at | TIMESTAMP |

---

# activity_tags

Purpose:
Flexible activity labeling

| Column | Type |
|---|---|
| id | UUID |
| name | VARCHAR(100) |
| color | VARCHAR(50) |
| created_at | TIMESTAMP |

---

# activity_tag_mappings

Purpose:
Many-to-many activity tags

| Column | Type |
|---|---|
| id | UUID |
| activity_id | UUID |
| tag_id | UUID |

---

# TRACKING DOMAIN

---

# activity_logs

Purpose:
Daily activity completion tracking

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| activity_id | UUID |
| sub_activity_id | UUID |
| completed | BOOLEAN |
| duration_minutes | INTEGER |
| completion_percentage | DECIMAL(5,2) |
| notes | TEXT |
| mood | VARCHAR(50) |
| energy_level | INTEGER |
| logged_at | TIMESTAMP |
| created_at | TIMESTAMP |
| updated_at | TIMESTAMP |

Indexes:
- user_id
- activity_id
- logged_at

---

# sessions

Purpose:
Focus sessions & timers

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| activity_id | UUID |
| session_type | VARCHAR(50) |
| started_at | TIMESTAMP |
| ended_at | TIMESTAMP |
| duration_minutes | INTEGER |
| session_quality | INTEGER |
| interruption_count | INTEGER |
| notes | TEXT |
| created_at | TIMESTAMP |

---

# streaks

Purpose:
Precomputed streak tracking

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| activity_id | UUID |
| current_streak | INTEGER |
| longest_streak | INTEGER |
| last_completed_at | TIMESTAMP |
| streak_status | VARCHAR(50) |
| updated_at | TIMESTAMP |

---

# REMINDER DOMAIN

---

# reminders

Purpose:
Reminder configuration

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| activity_id | UUID |
| title | VARCHAR(255) |
| message | TEXT |
| reminder_type | VARCHAR(50) |
| recurrence_rule | TEXT |
| scheduled_time | TIMESTAMP |
| timezone | VARCHAR(100) |
| is_active | BOOLEAN |
| last_triggered_at | TIMESTAMP |
| created_at | TIMESTAMP |
| updated_at | TIMESTAMP |

---

# notification_logs

Purpose:
Notification history tracking

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| reminder_id | UUID |
| notification_type | VARCHAR(50) |
| delivery_status | VARCHAR(50) |
| sent_at | TIMESTAMP |
| opened_at | TIMESTAMP |
| created_at | TIMESTAMP |

---

# ANALYTICS DOMAIN

---

# consistency_scores

Purpose:
Aggregated consistency scoring

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| activity_id | UUID |
| score | DECIMAL(5,2) |
| calculation_period | VARCHAR(50) |
| calculated_at | TIMESTAMP |

---

# weekly_summaries

Purpose:
Weekly reporting

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| week_start_date | DATE |
| total_completed_activities | INTEGER |
| total_focus_minutes | INTEGER |
| consistency_score | DECIMAL(5,2) |
| summary_json | JSONB |
| created_at | TIMESTAMP |

---

# monthly_summaries

Purpose:
Monthly reporting

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| month | INTEGER |
| year | INTEGER |
| total_completed_activities | INTEGER |
| total_focus_minutes | INTEGER |
| consistency_score | DECIMAL(5,2) |
| summary_json | JSONB |
| created_at | TIMESTAMP |

---

# SOCIAL DOMAIN

---

# social_profiles

Purpose:
Public profile metadata

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| public_username | VARCHAR(100) |
| tagline | VARCHAR(255) |
| consistency_rank | VARCHAR(100) |
| total_followers | INTEGER |
| total_following | INTEGER |
| public_visibility | BOOLEAN |
| created_at | TIMESTAMP |
| updated_at | TIMESTAMP |

---

# followers

Purpose:
Social graph

| Column | Type |
|---|---|
| id | UUID |
| follower_user_id | UUID |
| following_user_id | UUID |
| created_at | TIMESTAMP |

Indexes:
- follower_user_id
- following_user_id

---

# share_templates

Purpose:
Social sharing templates

| Column | Type |
|---|---|
| id | UUID |
| name | VARCHAR(255) |
| template_type | VARCHAR(100) |
| preview_image_url | TEXT |
| configuration_json | JSONB |
| created_at | TIMESTAMP |

---

# shared_reports

Purpose:
Generated social reports

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| template_id | UUID |
| report_type | VARCHAR(100) |
| image_url | TEXT |
| share_caption | TEXT |
| visibility | VARCHAR(50) |
| shared_at | TIMESTAMP |
| created_at | TIMESTAMP |

---

# badges

Purpose:
Achievements & milestones

| Column | Type |
|---|---|
| id | UUID |
| badge_name | VARCHAR(255) |
| badge_type | VARCHAR(100) |
| description | TEXT |
| icon_url | TEXT |
| created_at | TIMESTAMP |

---

# user_badges

Purpose:
Earned achievements

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| badge_id | UUID |
| earned_at | TIMESTAMP |

---

# AI DOMAIN

---

# ai_insights

Purpose:
AI-generated behavioral insights

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| insight_type | VARCHAR(100) |
| title | VARCHAR(255) |
| description | TEXT |
| confidence_score | DECIMAL(5,2) |
| metadata_json | JSONB |
| generated_at | TIMESTAMP |

---

# ai_recommendations

Purpose:
AI recommendations

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| recommendation_type | VARCHAR(100) |
| recommendation_text | TEXT |
| priority | VARCHAR(50) |
| accepted | BOOLEAN |
| generated_at | TIMESTAMP |

---

# VERIFICATION DOMAIN

---

# verification_records

Purpose:
Activity verification tracking

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| activity_log_id | UUID |
| verification_type | VARCHAR(100) |
| verification_status | VARCHAR(50) |
| confidence_score | DECIMAL(5,2) |
| evidence_json | JSONB |
| verified_at | TIMESTAMP |
| created_at | TIMESTAMP |

---

# reputation_scores

Purpose:
User consistency reputation

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| discipline_score | DECIMAL(5,2) |
| reliability_score | DECIMAL(5,2) |
| trust_score | DECIMAL(5,2) |
| calculated_at | TIMESTAMP |

---

# INTEGRATION DOMAIN

---

# connected_integrations

Purpose:
External service connections

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| integration_type | VARCHAR(100) |
| external_user_id | VARCHAR(255) |
| access_token | TEXT |
| refresh_token | TEXT |
| token_expiry | TIMESTAMP |
| connected_at | TIMESTAMP |

---

# imported_calendar_events

Purpose:
External calendar sync

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| external_event_id | VARCHAR(255) |
| title | VARCHAR(255) |
| starts_at | TIMESTAMP |
| ends_at | TIMESTAMP |
| provider | VARCHAR(100) |
| synced_at | TIMESTAMP |

---

# DEVICE & WEARABLE DOMAIN

---

# wearable_devices

Purpose:
Connected wearable devices

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| device_name | VARCHAR(255) |
| device_type | VARCHAR(100) |
| provider | VARCHAR(100) |
| connected_at | TIMESTAMP |
| last_synced_at | TIMESTAMP |

---

# health_metrics

Purpose:
Health sync storage

| Column | Type |
|---|---|
| id | UUID |
| user_id | UUID |
| metric_type | VARCHAR(100) |
| metric_value | DECIMAL(10,2) |
| recorded_at | TIMESTAMP |
| source | VARCHAR(100) |

Examples:
- steps
- calories
- sleep
- heart rate

---

# Suggested PostgreSQL Features

Recommended PostgreSQL features:
- JSONB
- GIN indexes
- partial indexes
- UUID support
- materialized views
- partitioning for logs
- full text search
- row-level security

---

# Suggested Indexes

High-priority indexes:

| Table | Index |
|---|---|
| activity_logs | user_id + logged_at |
| reminders | scheduled_time |
| sessions | user_id + started_at |
| ai_insights | user_id |
| followers | follower_user_id |
| health_metrics | user_id + recorded_at |

---

# Suggested Future Optimizations

As scale increases:
- partition activity_logs
- archive historical analytics
- introduce read replicas
- move analytics to separate pipelines
- add Redis caching
- use materialized reporting tables

---

# Long-Term Database Vision

The database architecture should support:
- millions of logs,
- real-time analytics,
- wearable integrations,
- AI intelligence systems,
- social ecosystems,
- and verification infrastructure.

The schema is intentionally designed to evolve gradually while maintaining:
- data integrity,
- modularity,
- scalability,
- and analytical flexibility.

---

# Final Database Goal

The database should become:
> the behavioral memory system of Consentra.

It should reliably store:
- actions,
- routines,
- behavioral patterns,
- progress,
- consistency,
- and identity evolution over time.