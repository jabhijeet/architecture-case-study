# Client Reporting Portal: Solution Design (synthetic)

## Overview

A web portal where institutional clients download their fund reports.

## Hosting

The portal is deployed to the private cloud platform in the eu-west region.

## Data

Reports are classified confidential. The portal stores client contact names and email addresses, so it processes personal data.

## Dependencies

The portal has no external vendors; all components are built in-house.

## Resilience

The portal is an important business service and must recover within 2 hours of an outage.
