# Market Data Ingest: Solution Design (synthetic)

## Overview

Ingests end-of-day prices from two vendors under our confidential market feeds contract and publishes them to internal consumers.

## Hosting

Runs on public cloud in the us-east region, close to the vendors' data centres.

## Data

Price data is classified internal. No personal data is processed.

## Dependencies

Feeds come from VND-017 and VND-042.

## Resilience

This is a standard service with a recovery time objective of 24 hours.
