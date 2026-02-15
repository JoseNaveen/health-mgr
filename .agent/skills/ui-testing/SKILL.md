# Testing Skill – React Native (Expo + React Query)

## Purpose

This skill defines the requirements and best practices for an agent responsible for writing **unit, integration, and component tests** in a React Native project built with **Expo** and **React Query**.

The goal is to ensure tests are:
- Deterministic
- Fast
- Maintainable
- Representative of real user behavior
- Independent of network, time, and device state

---

## Scope of Responsibility

The agent must be able to:
- Write unit tests for utilities, hooks, and pure functions
- Write component tests for screens and UI components
- Write integration-style tests involving React Query state
- Mock network calls, device APIs, and native modules
- Validate error states, loading states, and edge cases

The agent **must not**:
- Depend on real network calls
- Depend on real device hardware
- Test implementation details instead of behavior

---

## Tooling Requirements

The project uses:

- **Jest** – Test runner and assertion framework
- **@testing-library/react-native** – UI testing
- **jest-fetch-mock** or **MSW** – Network mocking
- **@tanstack/react-query** – Server state management
- **Expo SDK mocks** – For native APIs

The agent must understand how these tools interact.

---

## Testing Principles

### 1. Test Behavior, Not Implementation

- Prefer user-visible outcomes (text rendered, buttons enabled/disabled)
- Avoid testing internal state or private methods
- Avoid shallow rendering

✅ Good:
```ts
expect(screen.getByText("Profile loaded")).toBeTruthy();
