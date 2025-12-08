-- V1__baseline_schema.sql
-- Baseline migration for existing database schema
-- This migration establishes a baseline for Flyway without changing the existing schema

-- Since the database already exists with tables created by Hibernate,
-- this file serves as the baseline checkpoint.
-- We'll use flyway.baseline-on-migrate=true to apply this retroactively.

SELECT 1;
