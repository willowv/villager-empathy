# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## Unreleased

## [1.0.0] - 2026/12/30

### Added
- When looking at a Villager with this Jade plug-in enabled, view:
  - Whether they have a claimed bed
  - Whether they have a claimed meeting spot
  - Their current activity
- When looking at a bed or workstation, view:
  - The name of the owner, if they are within range (defaults to profession)
  - "Claimed", if there is an owner, but they are out of range
  - "Available", if there is no owner
  - "Non-Villager", if the block is not a Villager Point of Interest (only possible with other mods that can remove POI status)