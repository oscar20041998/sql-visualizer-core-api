# Feature Specification: Query Result Caching Layer

**Feature Directory**: `specs/001-query-result-caching/`
**Source Reference**: https://github.com/oscar20041998/sql-visualizer-core-api (README "Future Enhancements" — "Implement query caching layer with Redis")

## User Scenarios & Testing

### User Story 1 - Instant results for repeated queries (Priority: P1)

A developer submits the same SQL query for analysis multiple times (e.g., while iterating on a dashboard or re-loading a page). Instead of re-running the full parse and analysis pipeline every time, the system recognizes the query has already been analyzed and returns the previously computed result immediately.

**Why this priority**: This is the core value of the feature — without it, there is no caching benefit at all. It directly reduces server load and improves perceived responsiveness for the most common usage pattern (repeat analysis of the same query).

**Independent Test**: Submit an SQL query for analysis, record the response and response time. Submit the exact same query again and confirm the response content is identical and the response time is measurably faster than the first request.

**Acceptance Scenarios**:
1. **Given** a SQL query has never been analyzed before, **When** it is submitted for analysis, **Then** the system computes the analysis result and stores it for future reuse.
2. **Given** a SQL query has already been analyzed and its cached result has not expired, **When** the same query is submitted again, **Then** the system returns the stored result without re-running the full analysis pipeline.
3. **Given** two queries that are textually identical except for surrounding whitespace or letter casing of SQL keywords, **When** both are submitted, **Then** the second request is served from the cache as if it were the same query.

### User Story 2 - Cached results expire and stay fresh (Priority: P2)

An operator wants confidence that cached analysis results don't linger forever and become stale if the underlying analysis logic or supported SQL dialects change. Cached entries automatically expire after a configurable time period, and an operator can manually clear the cache when needed.

**Why this priority**: Freshness and control are necessary for trust in the cache, but the system already delivers its core value (Story 1) before this is in place. This story hardens the feature for production use.

**Independent Test**: Configure a short expiration period, analyze a query, wait past the expiration period, then resubmit the same query and confirm it is recomputed rather than served from a stale cache entry. Separately, trigger a manual cache clear and confirm a subsequent identical request is recomputed.

**Acceptance Scenarios**:
1. **Given** a cached analysis result whose configured expiration period has passed, **When** the same query is submitted again, **Then** the system recomputes the result and refreshes the cache entry.
2. **Given** an operator issues a request to clear cached results, **When** the clear operation completes, **Then** subsequent requests for previously cached queries are recomputed instead of served from cache.

### User Story 3 - Visibility into cache behavior (Priority: P3)

A developer or operator debugging performance wants to know, for a given analysis response, whether it was served from the cache or freshly computed, so they can reason about latency and verify the cache is working as expected.

**Why this priority**: This is an observability nicety on top of the core caching behavior; it improves trust and debuggability but is not required for the caching benefit itself to work.

**Independent Test**: Submit a new query and confirm the response is marked as freshly computed. Submit the same query again and confirm the response is marked as served from cache.

**Acceptance Scenarios**:
1. **Given** a query is analyzed for the first time, **When** the response is returned, **Then** it is marked as not served from cache.
2. **Given** a query is served from the cache, **When** the response is returned, **Then** it is marked as served from cache.

### Edge Cases

- What happens when the caching backend is temporarily unavailable? The system must still return a correct analysis result by falling back to direct computation rather than failing the request.
- What happens when many identical requests for an unseen query arrive at the same moment (cache stampede)? The system should avoid redundant duplicate computation where practical, or at minimum must not return incorrect/partial results.
- What happens with extremely large SQL query text used as a cache key? The system must handle it without errors (e.g., by hashing the query text rather than using it directly as a key).
- What happens when the same query is analyzed for different SQL dialects? Each dialect must be cached and looked up independently since results can differ per dialect.
- What happens when a cached entry's expiration boundary is reached exactly at request time? The request must consistently be treated as either a hit or a miss, never returning a corrupted or empty result.

## Requirements

### Functional Requirements

- **FR-001**: The system MUST cache the result of analyzing a SQL query, keyed by the normalized query text and the SQL dialect used for analysis.
- **FR-002**: The system MUST return a cached result for a query that matches a previously cached, non-expired entry, without re-running the full analysis pipeline.
- **FR-003**: The system MUST normalize query text for cache-key comparison so that differences in surrounding whitespace and letter casing of SQL keywords do not create separate cache entries for what is effectively the same query.
- **FR-004**: Cached entries MUST expire automatically after a configurable time period; requests for expired entries MUST be recomputed and the cache refreshed.
- **FR-005**: The system MUST provide a way for an operator to manually clear cached analysis results on demand.
- **FR-006**: If the caching backend is unavailable, the system MUST still return a correct analysis result by falling back to direct computation, without failing the request.
- **FR-007**: Each analysis response MUST indicate whether it was served from cache or freshly computed.
- **FR-008**: Cached results MUST be scoped independently per SQL dialect, so the same query text analyzed under different dialects does not share a cache entry.

## Key Entities

- **Cached Analysis Result**: A stored analysis outcome for a specific query. Key attributes: normalized query identifier (derived from query text and dialect), the analysis result payload, the time it was stored, and its expiration time. Related to the existing SQL analysis result produced by the analysis pipeline.

## Success Criteria

### Measurable Outcomes

- **SC-001**: For a repeated, unchanged query, at least 95% of cached responses are returned within 50 milliseconds, compared to the original (uncached) computation time.
- **SC-002**: Repeat analysis of the same query reduces server-side processing time by at least 80% compared to the initial (uncached) computation.
- **SC-003**: Zero stale (expired) cached results are ever returned to a requester in verification testing — every request past the expiration boundary triggers recomputation.
- **SC-004**: When the caching backend is unavailable, 100% of analysis requests still complete successfully with a correct result, with no request failures attributable to the cache.

## Assumptions

- Analysis results are deterministic for a given normalized query text and dialect (i.e., not user-specific), so cache entries can be shared globally across requesters rather than scoped per user.
- A default cache expiration period of 1 hour is a reasonable starting default and will be configurable rather than fixed in code.
- Manual cache clearing is an operator/administrative capability, not exposed to general end users.
