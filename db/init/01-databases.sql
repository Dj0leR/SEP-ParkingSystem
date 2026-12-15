-- Creates all application databases and users.
-- Executed only on first start (empty volume).

CREATE USER bank WITH PASSWORD 'bank';
CREATE DATABASE bank OWNER bank;

CREATE USER psp WITH PASSWORD 'psp';
CREATE DATABASE psp OWNER psp;

CREATE USER parking WITH PASSWORD 'parking';
CREATE DATABASE parking OWNER parking;
