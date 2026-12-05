# Portfolio Risk Service: Solution Design (synthetic)

## Overview

The Portfolio Risk Service calculates daily value-at-risk for internal portfolio managers.

## Hosting

The service will run on our public cloud tenancy in the EU Central region (eu-central).

## Data

It stores portfolio risk results, classified confidential, in a managed database with encryption enabled.
The service does not process personal data; all inputs are fund-level positions.

## Dependencies

Market data is sourced from an external provider (VND-017) over a private API.

## Operations

The team will run the service with standard on-call support.
