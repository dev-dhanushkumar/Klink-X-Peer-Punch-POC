-- V2__remove_message_and_description_columns.sql
-- Remove message column from commits table and description column from pull_requests table
-- This migration optimizes database storage by removing large TEXT fields that are now fetched on-demand from GitHub API

-- Remove message column from commits table
ALTER TABLE commits DROP COLUMN IF EXISTS message;

-- Remove description column from pull_requests table
ALTER TABLE pull_requests DROP COLUMN IF EXISTS description;