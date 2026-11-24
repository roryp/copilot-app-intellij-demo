# Known vulnerabilities in the legacy stack

Historical snapshot pulled from the [OSV.dev API](https://osv.dev) on 24 Nov 2026 for the original Spring Boot 2.5.6 baseline's exact resolved versions. Each ID links to its GitHub advisory; the CVE links go to NVD. Counts change as new advisories are published.

This is not a scan of the upgraded application. Re-scan resolved dependencies after any upgrade.

## Post-upgrade scan

On 24 Nov 2026, the resolved compile, runtime, and test dependencies for Spring Boot 4.2.0 were checked with the Java dependency CVE validator. The scan found no known CVEs requiring a fix.

**Bold** rows are the headline ones worth naming on stage.

## Summary

| Library | Advisories | Critical | High |
|---|---|---|---|
| jackson-databind 2.12.5 | 15 | 0 | 8 |
| commons-text 1.9 | 1 | 1 | 0 |
| snakeyaml 1.28 | 7 | 0 | 2 |
| log4j-core 2.14.1 | 8 | 2 | 1 |
| log4j-api 2.14.1 | 1 | 0 | 0 |
| h2 1.4.200 | 4 | 2 | 2 |
| spring-beans 5.3.12 | 2 | 1 | 1 |
| spring-webmvc 5.3.12 | 18 | 3 | 4 |
| spring-web 5.3.12 | 6 | 1 | 3 |
| spring-core 5.3.12 | 3 | 0 | 1 |
| spring-security-web 5.5.3 | 5 | 3 | 0 |
| spring-security-core 5.5.3 | 4 | 1 | 1 |
| tomcat-embed-core 9.0.54 | 45 | 8 | 21 |
| logback-core 1.2.6 | 8 | 0 | 1 |
| logback-classic 1.2.6 | 1 | 0 | 1 |
| spring-boot 2.5.6 | 2 | 0 | 2 |
| spring-boot-autoconfigure 2.5.6 | 1 | 0 | 1 |
| spring-expression 5.3.12 | 8 | 0 | 3 |
| spring-context 5.3.12 | 3 | 0 | 1 |

## Pinned in pom.xml (direct dependencies)

### `com.fasterxml.jackson.core:jackson-databind` 2.12.5 (15)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| **[CVE-2020-36518](https://nvd.nist.gov/vuln/detail/CVE-2020-36518)** | [GHSA-57j2-w4cx-62h2](https://github.com/advisories/GHSA-57j2-w4cx-62h2) | High | 2.13.2.1, 2.12.6.1 | Deeply nested json in jackson-databind |
| [CVE-2021-46877](https://nvd.nist.gov/vuln/detail/CVE-2021-46877) | [GHSA-3x8x-79m2-3w2w](https://github.com/advisories/GHSA-3x8x-79m2-3w2w) | High | 2.12.6, 2.13.1 | jackson-databind possible Denial of Service if using JDK serialization to serialize JsonNo |
| **[CVE-2022-42003](https://nvd.nist.gov/vuln/detail/CVE-2022-42003)** | [GHSA-jjjh-jjxp-wpff](https://github.com/advisories/GHSA-jjjh-jjxp-wpff) | High | 2.12.7.1, 2.13.4.2 | Uncontrolled Resource Consumption in Jackson-databind |
| **[CVE-2022-42004](https://nvd.nist.gov/vuln/detail/CVE-2022-42004)** | [GHSA-rgv9-q543-rqg4](https://github.com/advisories/GHSA-rgv9-q543-rqg4) | High | 2.12.7.1, 2.13.4 | Uncontrolled Resource Consumption in FasterXML jackson-databind |
| [CVE-2026-54512](https://nvd.nist.gov/vuln/detail/CVE-2026-54512) | [GHSA-j3rv-43j4-c7qm](https://github.com/advisories/GHSA-j3rv-43j4-c7qm) | High | 2.18.8, 3.1.4, 2.21.4 | jackson-databind has a PolymorphicTypeValidator bypass via generic type parameters that al |
| [CVE-2026-54513](https://nvd.nist.gov/vuln/detail/CVE-2026-54513) | [GHSA-rmj7-2vxq-3g9f](https://github.com/advisories/GHSA-rmj7-2vxq-3g9f) | High | 2.18.8, 2.21.4, 3.1.4 | jackson-databind has an array subtype allowlist bypass in BasicPolymorphicTypeValidator (a |
| [CVE-2026-91776](https://nvd.nist.gov/vuln/detail/CVE-2026-91776) | [GHSA-wv8q-qhhj-9h54](https://github.com/advisories/GHSA-wv8q-qhhj-9h54) | High | 2.18.11, 2.21.7, 2.22.3 | jackson-databind retains every unknown raw type ID  |
| [CVE-2026-91777](https://nvd.nist.gov/vuln/detail/CVE-2026-91777) | [GHSA-cxp5-3px4-pw24](https://github.com/advisories/GHSA-cxp5-3px4-pw24) | High | 2.21.7, 2.18.11, 2.22.3 | jackson-databind quadratic forward-reference completion  |
| [CVE-2026-19032](https://nvd.nist.gov/vuln/detail/CVE-2026-19032) | [GHSA-wjgm-6hv5-3cvf](https://github.com/advisories/GHSA-wjgm-6hv5-3cvf) | Moderate | 2.18.10, 2.21.6, 2.22.2 | jackson-databind: Path Deserialization Missing Scheme Allowlist for FileSystemProvider Res |
| [CVE-2026-50193](https://nvd.nist.gov/vuln/detail/CVE-2026-50193) | [GHSA-3wrr-7qpf-2prh](https://github.com/advisories/GHSA-3wrr-7qpf-2prh) | Moderate | 2.14.0 | jackson-databind: Deeply nested JsonNode throws StackOverflowError for toString() |
| [CVE-2026-54514](https://nvd.nist.gov/vuln/detail/CVE-2026-54514) | [GHSA-hgj6-7826-r7m5](https://github.com/advisories/GHSA-hgj6-7826-r7m5) | Moderate | 2.18.8, 2.21.4 | jackson-databind: InetSocketAddress deserialization triggers eager DNS resolution (SSRF) |
| [CVE-2026-54515](https://nvd.nist.gov/vuln/detail/CVE-2026-54515) | [GHSA-5jmj-h7xm-6q6v](https://github.com/advisories/GHSA-5jmj-h7xm-6q6v) | Moderate | 3.1.4, 2.18.9, 2.21.5, 2.22.1 | jackson-databind has case-insensitive deserialization bypasses per-property @JsonIgnorePro |
| [CVE-2026-59889](https://nvd.nist.gov/vuln/detail/CVE-2026-59889) | [GHSA-5gvw-p9qm-jgwh](https://github.com/advisories/GHSA-5gvw-p9qm-jgwh) | Moderate | 2.21.5, 2.18.9, 2.22.1 | jackson-databind: @JsonView bypassed for @JsonUnwrapped container properties on deserializ |
| [CVE-2026-77310](https://nvd.nist.gov/vuln/detail/CVE-2026-77310) | [GHSA-vvgp-rfg2-7rr6](https://github.com/advisories/GHSA-vvgp-rfg2-7rr6) | Moderate | 2.18.9, 2.21.5, 2.22.1 | jackson-databind: Incomplete fix for CVE-2026-54514: eager DNS resolution (SSRF) still pre |
| [CVE-2026-83557](https://nvd.nist.gov/vuln/detail/CVE-2026-83557) | [GHSA-gx83-3vf8-gh7j](https://github.com/advisories/GHSA-gx83-3vf8-gh7j) | Moderate | 2.18.10, 2.21.6, 2.22.2 | jackson-databind: Comparable missing from DefaultBaseTypeLimitingValidator's unsafe base t |

### `org.apache.commons:commons-text` 1.9 (1)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| **[CVE-2022-42889](https://nvd.nist.gov/vuln/detail/CVE-2022-42889)** | [GHSA-599f-7c49-w659](https://github.com/advisories/GHSA-599f-7c49-w659) | Critical | 1.10.0 | Arbitrary code execution in Apache Commons Text |

### `org.yaml:snakeyaml` 1.28 (7)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| **[CVE-2022-1471](https://nvd.nist.gov/vuln/detail/CVE-2022-1471)** | [GHSA-mjmj-j48q-9wg2](https://github.com/advisories/GHSA-mjmj-j48q-9wg2) | High | 2.0 | SnakeYaml Constructor Deserialization Remote Code Execution |
| [CVE-2022-25857](https://nvd.nist.gov/vuln/detail/CVE-2022-25857) | [GHSA-3mc7-4q67-w48m](https://github.com/advisories/GHSA-3mc7-4q67-w48m) | High | 1.31 | Uncontrolled Resource Consumption in snakeyaml |
| [CVE-2022-38749](https://nvd.nist.gov/vuln/detail/CVE-2022-38749) | [GHSA-c4r9-r8fh-9vj2](https://github.com/advisories/GHSA-c4r9-r8fh-9vj2) | Moderate | 1.31 | snakeYAML before 1.31 vulnerable to Denial of Service due to Out-of-bounds Write |
| [CVE-2022-38750](https://nvd.nist.gov/vuln/detail/CVE-2022-38750) | [GHSA-hhhw-99gj-p3c3](https://github.com/advisories/GHSA-hhhw-99gj-p3c3) | Moderate | 1.31 | snakeYAML before 1.31 vulnerable to Denial of Service due to Out-of-bounds Write |
| [CVE-2022-38751](https://nvd.nist.gov/vuln/detail/CVE-2022-38751) | [GHSA-98wm-3w3q-mw94](https://github.com/advisories/GHSA-98wm-3w3q-mw94) | Moderate | 1.31 | snakeYAML before 1.31 vulnerable to Denial of Service due to Out-of-bounds Write |
| [CVE-2022-38752](https://nvd.nist.gov/vuln/detail/CVE-2022-38752) | [GHSA-9w3m-gqgf-c4p9](https://github.com/advisories/GHSA-9w3m-gqgf-c4p9) | Moderate | 1.32 | snakeYAML before 1.32 vulnerable to Denial of Service due to Out-of-bounds Write |
| [CVE-2022-41854](https://nvd.nist.gov/vuln/detail/CVE-2022-41854) | [GHSA-w37g-rhq8-7m4j](https://github.com/advisories/GHSA-w37g-rhq8-7m4j) | Moderate | 1.32 | Snakeyaml vulnerable to Stack overflow leading to denial of service |

### `org.apache.logging.log4j:log4j-core` 2.14.1 (8)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| **[CVE-2021-44228](https://nvd.nist.gov/vuln/detail/CVE-2021-44228)** | [GHSA-jfh8-c2jp-5v3q](https://github.com/advisories/GHSA-jfh8-c2jp-5v3q) | Critical | 2.15.0, 2.3.1, 2.12.2 | Remote code injection in Log4j |
| **[CVE-2021-45046](https://nvd.nist.gov/vuln/detail/CVE-2021-45046)** | [GHSA-7rjr-3q55-vv33](https://github.com/advisories/GHSA-7rjr-3q55-vv33) | Critical | 2.16.0, 2.12.2, 2.3.1 | Incomplete fix for Apache Log4j vulnerability |
| [CVE-2021-45105](https://nvd.nist.gov/vuln/detail/CVE-2021-45105) | [GHSA-p6xc-xr62-6r2g](https://github.com/advisories/GHSA-p6xc-xr62-6r2g) | High | 2.12.3, 2.17.0, 2.3.1 | Apache Log4j2 vulnerable to Improper Input Validation and Uncontrolled Recursion |
| [CVE-2021-44832](https://nvd.nist.gov/vuln/detail/CVE-2021-44832) | [GHSA-8489-44mv-ggj8](https://github.com/advisories/GHSA-8489-44mv-ggj8) | Moderate | 2.3.2, 2.12.4, 2.17.1 | Improper Input Validation and Injection in Apache Log4j2 |
| [CVE-2025-68161](https://nvd.nist.gov/vuln/detail/CVE-2025-68161) | [GHSA-vc5p-v9hr-52mj](https://github.com/advisories/GHSA-vc5p-v9hr-52mj) | Moderate | 2.25.3 | Apache Log4j does not verify the TLS hostname in its Socket Appender |
| [CVE-2026-34477](https://nvd.nist.gov/vuln/detail/CVE-2026-34477) | [GHSA-6hg6-v5c8-fphq](https://github.com/advisories/GHSA-6hg6-v5c8-fphq) | Moderate | 2.25.4 | Apache Log4j Core: `verifyHostName` attribute silently ignored in TLS configuration |
| [CVE-2026-34479](https://nvd.nist.gov/vuln/detail/CVE-2026-34479) | [GHSA-h383-gmxw-35v2](https://github.com/advisories/GHSA-h383-gmxw-35v2) | Moderate | 2.25.4 | Apache Log4j 1 to Log4j 2 bridge: silent log event loss in Log4j1XmlLayout due to unescape |
| [CVE-2026-34480](https://nvd.nist.gov/vuln/detail/CVE-2026-34480) | [GHSA-3pxv-7cmr-fjr4](https://github.com/advisories/GHSA-3pxv-7cmr-fjr4) | Moderate | 2.25.4 | Apache Log4j Core: Silent log event loss in XmlLayout due to unescaped XML 1.0 forbidden c |

### `org.apache.logging.log4j:log4j-api` 2.14.1 (1)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2026-49844](https://nvd.nist.gov/vuln/detail/CVE-2026-49844) | [GHSA-qv9r-c865-cp47](https://github.com/advisories/GHSA-qv9r-c865-cp47) | Moderate | 2.25.5, 2.26.1 | Apache Log4j API: Improper encoding of non-finite floating-point values during MapMessage  |

## Brought in by Spring Boot 2.5.6

### `com.h2database:h2` 1.4.200 (4)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| **[CVE-2021-42392](https://nvd.nist.gov/vuln/detail/CVE-2021-42392)** | [GHSA-h376-j262-vhq6](https://github.com/advisories/GHSA-h376-j262-vhq6) | Critical | 2.0.206 | RCE in H2 Console |
| **[CVE-2022-23221](https://nvd.nist.gov/vuln/detail/CVE-2022-23221)** | [GHSA-45hx-wfhj-473x](https://github.com/advisories/GHSA-45hx-wfhj-473x) | Critical | 2.1.210 | Arbitrary code execution in H2 Console |
| [CVE-2021-23463](https://nvd.nist.gov/vuln/detail/CVE-2021-23463) | [GHSA-7rpj-hg47-cx62](https://github.com/advisories/GHSA-7rpj-hg47-cx62) | High | 2.0.202 | Improper Restriction of XML External Entity Reference in com.h2database:h2. |
| [CVE-2022-45868](https://nvd.nist.gov/vuln/detail/CVE-2022-45868) | [GHSA-22wj-vf5f-wrvj](https://github.com/advisories/GHSA-22wj-vf5f-wrvj) | High | 2.2.220 | Password exposure in H2 Database  |

### `org.springframework:spring-beans` 5.3.12 (2)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| **[CVE-2022-22965](https://nvd.nist.gov/vuln/detail/CVE-2022-22965)** | [GHSA-36p3-wjmg-h94x](https://github.com/advisories/GHSA-36p3-wjmg-h94x) | Critical | 5.2.20.RELEASE, 5.3.18 | Remote Code Execution in Spring Framework |
| [CVE-2022-22970](https://nvd.nist.gov/vuln/detail/CVE-2022-22970) | [GHSA-hh26-6xwr-ggv7](https://github.com/advisories/GHSA-hh26-6xwr-ggv7) | High | 5.2.22.RELEASE, 5.3.20 | Denial of service in Spring Framework |

### `org.springframework:spring-webmvc` 5.3.12 (18)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| **[CVE-2022-22965](https://nvd.nist.gov/vuln/detail/CVE-2022-22965)** | [GHSA-36p3-wjmg-h94x](https://github.com/advisories/GHSA-36p3-wjmg-h94x) | Critical | 5.2.20.RELEASE, 5.3.18 | Remote Code Execution in Spring Framework |
| [CVE-2023-20860](https://nvd.nist.gov/vuln/detail/CVE-2023-20860) | [GHSA-7phw-cxx7-q9vq](https://github.com/advisories/GHSA-7phw-cxx7-q9vq) | Critical | 6.0.7, 5.3.26 | Spring Framework is vulnerable to security bypass via mvcRequestMatcher pattern mismatch |
| [CVE-2026-47884](https://nvd.nist.gov/vuln/detail/CVE-2026-47884) | [GHSA-pc63-qcmh-9cmg](https://github.com/advisories/GHSA-pc63-qcmh-9cmg) | Critical | 7.0.9 | Spring Framework Improper Path Limitation in XsltView |
| [CVE-2024-38816](https://nvd.nist.gov/vuln/detail/CVE-2024-38816) | [GHSA-cx7f-g6mp-7hqm](https://github.com/advisories/GHSA-cx7f-g6mp-7hqm) | High | 6.1.13 | Path traversal vulnerability in functional web frameworks |
| [CVE-2024-38819](https://nvd.nist.gov/vuln/detail/CVE-2024-38819) | [GHSA-g5vr-rgqm-vf78](https://github.com/advisories/GHSA-g5vr-rgqm-vf78) | High | 6.1.14 | Spring Framework Path Traversal vulnerability |
| [CVE-2026-41842](https://nvd.nist.gov/vuln/detail/CVE-2026-41842) | [GHSA-x23c-287f-qqv5](https://github.com/advisories/GHSA-x23c-287f-qqv5) | High | 7.0.8, 6.2.19 | Spring Framework Denial of Service via Versioned Resources in Spring MVC and WebFlux |
| [CVE-2026-41845](https://nvd.nist.gov/vuln/detail/CVE-2026-41845) | [GHSA-3chg-m5w7-qfv5](https://github.com/advisories/GHSA-3chg-m5w7-qfv5) | High | 7.0.8, 6.2.19 | Spring Framework Cross-site Scripting via JavaScriptUtils |
| [CVE-2024-38828](https://nvd.nist.gov/vuln/detail/CVE-2024-38828) | [GHSA-w3c8-7r8f-9jp8](https://github.com/advisories/GHSA-w3c8-7r8f-9jp8) | Moderate | 5.3.42 | Spring MVC controller vulnerable to a DoS attack |
| [CVE-2025-41242](https://nvd.nist.gov/vuln/detail/CVE-2025-41242) | [GHSA-r936-gwx5-v52f](https://github.com/advisories/GHSA-r936-gwx5-v52f) | Moderate | 6.2.10 | Spring Framework MVC Applications Path Traversal Vulnerability |
| [CVE-2026-22737](https://nvd.nist.gov/vuln/detail/CVE-2026-22737) | [GHSA-4773-3jfm-qmx3](https://github.com/advisories/GHSA-4773-3jfm-qmx3) | Moderate | 7.0.6, 6.2.17 | Spring Framework Improper Path Limitation with Script View Templates |
| [CVE-2026-22745](https://nvd.nist.gov/vuln/detail/CVE-2026-22745) | [GHSA-6p4f-wcwh-5vvm](https://github.com/advisories/GHSA-6p4f-wcwh-5vvm) | Moderate | 7.0.7, 6.2.18 | Spring MVC and WebFlux applications are vulnerable to Denial of Service attacks when resol |
| [CVE-2026-41841](https://nvd.nist.gov/vuln/detail/CVE-2026-41841) | [GHSA-mq64-j8f9-9gcj](https://github.com/advisories/GHSA-mq64-j8f9-9gcj) | Moderate | 7.0.8, 6.2.19 | Spring Framework Information Disclosure via Static Resource Cache in Spring MVC and WebFlu |
| [CVE-2026-41843](https://nvd.nist.gov/vuln/detail/CVE-2026-41843) | [GHSA-72pg-x5f8-j25j](https://github.com/advisories/GHSA-72pg-x5f8-j25j) | Moderate | 7.0.8, 6.2.19 | Spring Framework Path Traversal via Versioned Static Resources in Spring MVC and WebFlux |
| [CVE-2026-41844](https://nvd.nist.gov/vuln/detail/CVE-2026-41844) | [GHSA-h3qp-gqrc-q736](https://github.com/advisories/GHSA-h3qp-gqrc-q736) | Moderate | 7.0.8, 6.2.19 | Spring Framework Open Redirect in Spring MVC and WebFlux |
| [CVE-2026-41846](https://nvd.nist.gov/vuln/detail/CVE-2026-41846) | [GHSA-957g-f97v-vppc](https://github.com/advisories/GHSA-957g-f97v-vppc) | Moderate | 7.0.8, 6.2.19 | Spring Framework Cross-site Scripting via JSP Form Tags |
| [CVE-2026-41853](https://nvd.nist.gov/vuln/detail/CVE-2026-41853) | [GHSA-cjpg-rgq5-fr37](https://github.com/advisories/GHSA-cjpg-rgq5-fr37) | Moderate | 7.0.8, 6.2.19 | Spring Framework Multipart Request Smuggling in Spring MVC and WebFlux |
| [CVE-2026-22735](https://nvd.nist.gov/vuln/detail/CVE-2026-22735) | [GHSA-6hcq-hmm3-jj3c](https://github.com/advisories/GHSA-6hcq-hmm3-jj3c) | Low | 7.0.6, 6.2.17 | Spring MVC and WebFlux has Server Sent Event stream corruption |
| [CVE-2026-22741](https://nvd.nist.gov/vuln/detail/CVE-2026-22741) | [GHSA-wg35-8jpf-2xv3](https://github.com/advisories/GHSA-wg35-8jpf-2xv3) | Low | 7.0.7, 6.2.18 | Spring MVC and WebFlux applications are vulnerable to cache poisoning when resolving stati |

### `org.springframework:spring-web` 5.3.12 (6)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2016-1000027](https://nvd.nist.gov/vuln/detail/CVE-2016-1000027) | [GHSA-4wrc-f8pq-fpqp](https://github.com/advisories/GHSA-4wrc-f8pq-fpqp) | Critical | 6.0.0 | Pivotal Spring Framework contains unsafe Java deserialization methods |
| [CVE-2024-22243](https://nvd.nist.gov/vuln/detail/CVE-2024-22243) | [GHSA-ccgv-vj62-xf9h](https://github.com/advisories/GHSA-ccgv-vj62-xf9h) | High | 6.1.4, 6.0.17, 5.3.32 | Spring Web vulnerable to Open Redirect or Server Side Request Forgery |
| [CVE-2024-22259](https://nvd.nist.gov/vuln/detail/CVE-2024-22259) | [GHSA-hgjh-9rj2-g67j](https://github.com/advisories/GHSA-hgjh-9rj2-g67j) | High | 6.1.5, 6.0.18, 5.3.33 | Spring Framework URL Parsing with Host Validation Vulnerability |
| [CVE-2024-22262](https://nvd.nist.gov/vuln/detail/CVE-2024-22262) | [GHSA-2wrp-6fg6-hmc5](https://github.com/advisories/GHSA-2wrp-6fg6-hmc5) | High | 5.3.34, 6.0.19, 6.1.6 | Spring Framework URL Parsing with Host Validation |
| [CVE-2024-38809](https://nvd.nist.gov/vuln/detail/CVE-2024-38809) | [GHSA-2rmj-mq67-h97g](https://github.com/advisories/GHSA-2rmj-mq67-h97g) | Moderate | 5.3.38, 6.0.23, 6.1.12 | Spring Framework DoS via conditional HTTP request |
| [CVE-2024-38820](https://nvd.nist.gov/vuln/detail/CVE-2024-38820) | [GHSA-4gc7-5j7h-4qph](https://github.com/advisories/GHSA-4gc7-5j7h-4qph) | Moderate | 6.1.14 | Spring Framework DataBinder Case Sensitive Match Exception |

### `org.springframework:spring-core` 5.3.12 (3)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2025-41249](https://nvd.nist.gov/vuln/detail/CVE-2025-41249) | [GHSA-jmp9-x22r-554x](https://github.com/advisories/GHSA-jmp9-x22r-554x) | High | 6.2.11 | Spring Framework annotation detection mechanism may result in improper authorization |
| [CVE-2021-22060](https://nvd.nist.gov/vuln/detail/CVE-2021-22060) | [GHSA-6gf2-pvqw-37ph](https://github.com/advisories/GHSA-6gf2-pvqw-37ph) | Moderate | 5.3.14, 5.2.19 | Log entry injection in Spring Framework |
| [CVE-2026-41848](https://nvd.nist.gov/vuln/detail/CVE-2026-41848) | [GHSA-659m-px2c-25wj](https://github.com/advisories/GHSA-659m-px2c-25wj) | Low | 7.0.8, 6.2.19 | Spring Framework Denial of Service via AntPathMatcher |

### `org.springframework.security:spring-security-web` 5.5.3 (5)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2022-22978](https://nvd.nist.gov/vuln/detail/CVE-2022-22978) | [GHSA-hh32-7344-cg2f](https://github.com/advisories/GHSA-hh32-7344-cg2f) | Critical | 5.5.7, 5.6.4, 5.4.11 | Authorization bypass in Spring Security |
| [CVE-2024-38821](https://nvd.nist.gov/vuln/detail/CVE-2024-38821) | [GHSA-c4q5-6c82-3qpw](https://github.com/advisories/GHSA-c4q5-6c82-3qpw) | Critical | 5.7.13, 5.8.15, 6.2.7, 6.0.13, 6.1.11, 6.3.4 | Spring Security vulnerable to Authorization Bypass of Static Resources in WebFlux Applicat |
| [CVE-2026-22732](https://nvd.nist.gov/vuln/detail/CVE-2026-22732) | [GHSA-mf92-479x-3373](https://github.com/advisories/GHSA-mf92-479x-3373) | Critical | 6.5.9, 7.0.4 | Spring Security HTTP Headers Are not Written Under Some Conditions |
| [CVE-2026-41706](https://nvd.nist.gov/vuln/detail/CVE-2026-41706) | [GHSA-x2r2-rvhq-2mqv](https://github.com/advisories/GHSA-x2r2-rvhq-2mqv) | Moderate | 7.0.6, 6.5.11 | Spring Security: Open Redirect via Unvalidated Post-Login Redirect URL Stored in CookieReq |
| [CVE-2026-47838](https://nvd.nist.gov/vuln/detail/CVE-2026-47838) | [GHSA-293q-567p-wmwq](https://github.com/advisories/GHSA-293q-567p-wmwq) | Moderate | 6.5.11 | Spring Security Vulnerable to Unauthorized User Impersonation when Using X.509 Client Cert |

### `org.springframework.security:spring-security-core` 5.5.3 (4)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2022-22978](https://nvd.nist.gov/vuln/detail/CVE-2022-22978) | [GHSA-hh32-7344-cg2f](https://github.com/advisories/GHSA-hh32-7344-cg2f) | Critical | 5.5.7, 5.6.4, 5.4.11 | Authorization bypass in Spring Security |
| [CVE-2024-22257](https://nvd.nist.gov/vuln/detail/CVE-2024-22257) | [GHSA-f3jh-qvm4-mg39](https://github.com/advisories/GHSA-f3jh-qvm4-mg39) | High | 5.7.12, 5.8.11, 6.1.8, 6.2.3 | Erroneous authentication pass in Spring Security |
| [CVE-2022-22976](https://nvd.nist.gov/vuln/detail/CVE-2022-22976) | [GHSA-wx54-3278-m5g4](https://github.com/advisories/GHSA-wx54-3278-m5g4) | Moderate | 5.5.7, 5.6.4 | Integer overflow in BCrypt class in Spring Security |
| [CVE-2024-38827](https://nvd.nist.gov/vuln/detail/CVE-2024-38827) | [GHSA-q3v6-hm2v-pw99](https://github.com/advisories/GHSA-q3v6-hm2v-pw99) | Moderate | 5.7.14, 5.8.16, 6.0.14, 6.1.12, 6.2.8, 6.3.5 | Spring Framework has Authorization Bypass for Case Sensitive Comparisons |

### `org.apache.tomcat.embed:tomcat-embed-core` 9.0.54 (45)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2025-24813](https://nvd.nist.gov/vuln/detail/CVE-2025-24813) | [GHSA-83qj-6fr2-vhqg](https://github.com/advisories/GHSA-83qj-6fr2-vhqg) | Critical | 11.0.3, 10.1.35, 9.0.99 | Apache Tomcat: Potential RCE and/or information disclosure and/or information corruption w |
| [CVE-2026-41293](https://nvd.nist.gov/vuln/detail/CVE-2026-41293) | [GHSA-r29c-68gh-xp6x](https://github.com/advisories/GHSA-r29c-68gh-xp6x) | Critical | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat - HTTP/2 request headers not validated |
| [CVE-2026-43512](https://nvd.nist.gov/vuln/detail/CVE-2026-43512) | [GHSA-h6fc-48rj-7qqh](https://github.com/advisories/GHSA-h6fc-48rj-7qqh) | Critical | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat - Digest authenticator will authenticate any unknown user |
| [CVE-2026-43515](https://nvd.nist.gov/vuln/detail/CVE-2026-43515) | [GHSA-5m62-pw8w-7w9f](https://github.com/advisories/GHSA-5m62-pw8w-7w9f) | Critical | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat - Security constraints not correctly applied |
| [CVE-2026-55276](https://nvd.nist.gov/vuln/detail/CVE-2026-55276) | [GHSA-mqg3-r7h5-24x4](https://github.com/advisories/GHSA-mqg3-r7h5-24x4) | Critical | 11.0.23, 10.1.56, 9.0.119 | Apache Tomcat has an Always-Incorrect Control Flow Implementation vulnerability |
| [CVE-2026-65182](https://nvd.nist.gov/vuln/detail/CVE-2026-65182) | [GHSA-gcx9-497g-6cp6](https://github.com/advisories/GHSA-gcx9-497g-6cp6) | Critical | 11.0.25, 10.1.58, 9.0.121 | Apache Tomcat has an Improper Access Control, Incorrect Authorization vulnerability |
| [CVE-2026-65905](https://nvd.nist.gov/vuln/detail/CVE-2026-65905) | [GHSA-9xv2-5v5q-p794](https://github.com/advisories/GHSA-9xv2-5v5q-p794) | Critical | 11.0.25, 10.1.58, 9.0.121 | Apache Tomcat's DIGEST authenticator has an Authentication Bypass by Capture-replay vulner |
| [CVE-2026-68525](https://nvd.nist.gov/vuln/detail/CVE-2026-68525) | [GHSA-h3x4-894j-xpx5](https://github.com/advisories/GHSA-h3x4-894j-xpx5) | Critical | 11.0.25, 10.1.58, 9.0.121 | Apache Tomcat's FORM authentication process has an Incorrect Authorization vulnerability |
| [CVE-2022-42252](https://nvd.nist.gov/vuln/detail/CVE-2022-42252) | [GHSA-p22x-g9px-3945](https://github.com/advisories/GHSA-p22x-g9px-3945) | High | 8.5.83, 9.0.68, 10.0.27, 10.1.1 | Apache Tomcat may reject request containing invalid Content-Length header |
| [CVE-2022-45143](https://nvd.nist.gov/vuln/detail/CVE-2022-45143) | [GHSA-rq2w-37h9-vg94](https://github.com/advisories/GHSA-rq2w-37h9-vg94) | High | 8.5.84, 9.0.69, 10.1.2 | Apache Tomcat improperly escapes input from JsonErrorReportValve |
| [CVE-2023-24998](https://nvd.nist.gov/vuln/detail/CVE-2023-24998) | [GHSA-hfrx-6qgj-fp6c](https://github.com/advisories/GHSA-hfrx-6qgj-fp6c) | High | 10.1.5, 11.0.0-M5, 8.5.88, 9.0.71 | Apache Commons FileUpload denial of service vulnerability |
| [CVE-2023-46589](https://nvd.nist.gov/vuln/detail/CVE-2023-46589) | [GHSA-fccv-jmmp-qg76](https://github.com/advisories/GHSA-fccv-jmmp-qg76) | High | 11.0.0-M11, 10.1.16, 9.0.83, 8.5.96 | Apache Tomcat Improper Input Validation vulnerability |
| [CVE-2024-34750](https://nvd.nist.gov/vuln/detail/CVE-2024-34750) | [GHSA-wm9w-rjj3-j356](https://github.com/advisories/GHSA-wm9w-rjj3-j356) | High | 11.0.0-M21, 10.1.25, 9.0.90 | Apache Tomcat - Denial of Service |
| [CVE-2024-38286](https://nvd.nist.gov/vuln/detail/CVE-2024-38286) | [GHSA-7jqf-v358-p8g7](https://github.com/advisories/GHSA-7jqf-v358-p8g7) | High | 11.0.0-M21, 10.1.25, 9.0.90 | Apache Tomcat Allocation of Resources Without Limits or Throttling vulnerability |
| [CVE-2024-50379](https://nvd.nist.gov/vuln/detail/CVE-2024-50379) | [GHSA-5j33-cvvr-w245](https://github.com/advisories/GHSA-5j33-cvvr-w245) | High | 11.0.2, 10.1.34, 9.0.98 | Apache Tomcat Time-of-check Time-of-use (TOCTOU) Race Condition vulnerability |
| [CVE-2024-56337](https://nvd.nist.gov/vuln/detail/CVE-2024-56337) | [GHSA-27hp-xhwr-wr2m](https://github.com/advisories/GHSA-27hp-xhwr-wr2m) | High | 11.0.2, 10.1.34, 9.0.98 | Apache Tomcat Time-of-check Time-of-use (TOCTOU) Race Condition vulnerability |
| [CVE-2025-48988](https://nvd.nist.gov/vuln/detail/CVE-2025-48988) | [GHSA-h3gc-qfqq-6h8f](https://github.com/advisories/GHSA-h3gc-qfqq-6h8f) | High | 11.0.8, 10.1.42, 9.0.106 | Apache Tomcat - DoS in multipart upload |
| [CVE-2025-48989](https://nvd.nist.gov/vuln/detail/CVE-2025-48989) | [GHSA-gqp3-2cvr-x8m3](https://github.com/advisories/GHSA-gqp3-2cvr-x8m3) | High | 11.0.10, 10.1.44, 9.0.108 | Apache Tomcat Improper Resource Shutdown or Release vulnerability |
| [CVE-2025-52520](https://nvd.nist.gov/vuln/detail/CVE-2025-52520) | [GHSA-wr62-c79q-cv37](https://github.com/advisories/GHSA-wr62-c79q-cv37) | High | 11.0.9, 10.1.43, 9.0.107 | Apache Tomcat Catalina is vulnerable to DoS attack through bypassing of size limits |
| [CVE-2025-53506](https://nvd.nist.gov/vuln/detail/CVE-2025-53506) | [GHSA-25xr-qj8w-c4vf](https://github.com/advisories/GHSA-25xr-qj8w-c4vf) | High | 9.0.107, 10.1.43, 11.0.9 | Apache Tomcat Coyote vulnerable to Denial of Service via excessive HTTP/2 streams |
| [CVE-2025-55752](https://nvd.nist.gov/vuln/detail/CVE-2025-55752) | [GHSA-wmwf-9ccg-fff5](https://github.com/advisories/GHSA-wmwf-9ccg-fff5) | High | 11.0.11, 10.1.45, 9.0.109 | Apache Tomcat Vulnerable to Relative Path Traversal |
| [CVE-2026-24880](https://nvd.nist.gov/vuln/detail/CVE-2026-24880) | [GHSA-563x-q5rq-57qp](https://github.com/advisories/GHSA-563x-q5rq-57qp) | High | 9.0.116, 10.1.52, 11.0.20 | Apache Tomcat has an HTTP Request/Response Smuggling vulnerability |
| [CVE-2026-34483](https://nvd.nist.gov/vuln/detail/CVE-2026-34483) | [GHSA-rv64-5gf8-9qq8](https://github.com/advisories/GHSA-rv64-5gf8-9qq8) | High | 9.0.116, 10.1.54, 11.0.21 | Apache Tomcat has an Improper Encoding or Escaping of Output vulnerability in the JsonAcce |
| [CVE-2026-34487](https://nvd.nist.gov/vuln/detail/CVE-2026-34487) | [GHSA-x4m4-345f-5h5g](https://github.com/advisories/GHSA-x4m4-345f-5h5g) | High | 9.0.117, 10.1.54, 11.0.21 | Apache Tomcat vulnerable to Insertion of Sensitive Information into Log File |
| [CVE-2026-41284](https://nvd.nist.gov/vuln/detail/CVE-2026-41284) | [GHSA-gx5v-xp9w-j4cg](https://github.com/advisories/GHSA-gx5v-xp9w-j4cg) | High | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat: Unbounded read in WebDAV LOCK and  PROPFIND handling |
| [CVE-2026-42498](https://nvd.nist.gov/vuln/detail/CVE-2026-42498) | [GHSA-fv25-8xcx-gqjc](https://github.com/advisories/GHSA-fv25-8xcx-gqjc) | High | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat - WebSocket authentication header exposure |
| [CVE-2026-43513](https://nvd.nist.gov/vuln/detail/CVE-2026-43513) | [GHSA-5mp6-jrq3-r938](https://github.com/advisories/GHSA-5mp6-jrq3-r938) | High | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat: LockOutRealm treats user names as case-sensitive |
| [CVE-2026-53404](https://nvd.nist.gov/vuln/detail/CVE-2026-53404) | [GHSA-h792-v28v-ppgr](https://github.com/advisories/GHSA-h792-v28v-ppgr) | High | 11.0.23, 10.1.56, 9.0.119 | Apache Tomcat's rewrite valve has an Always-Incorrect Control Flow Implementation vulnerab |
| [CVE-2026-55957](https://nvd.nist.gov/vuln/detail/CVE-2026-55957) | [GHSA-7895-gffq-w6jq](https://github.com/advisories/GHSA-7895-gffq-w6jq) | High | 11.0.5, 10.1.37, 9.0.101 | Apache Tomcat has a Missing Critical Step in Authentication vulnerability |
| [CVE-2023-41080](https://nvd.nist.gov/vuln/detail/CVE-2023-41080) | [GHSA-q3mw-pvr8-9ggc](https://github.com/advisories/GHSA-q3mw-pvr8-9ggc) | Moderate | 8.5.93, 9.0.80, 10.1.13, 11.0.0-M11 | Apache Tomcat Open Redirect vulnerability |
| [CVE-2023-42795](https://nvd.nist.gov/vuln/detail/CVE-2023-42795) | [GHSA-g8pj-r55q-5c2v](https://github.com/advisories/GHSA-g8pj-r55q-5c2v) | Moderate | 10.1.14, 9.0.81, 8.5.94, 11.0.0-M12 | Apache Tomcat Incomplete Cleanup vulnerability |
| [CVE-2023-44487](https://nvd.nist.gov/vuln/detail/CVE-2023-44487) | [GHSA-qppj-fm5r-hxr3](https://github.com/advisories/GHSA-qppj-fm5r-hxr3) | Moderate | 11.0.0-M12, 10.1.14, 9.0.81, 8.5.94 | HTTP/2 Stream Cancellation Attack |
| [CVE-2023-45648](https://nvd.nist.gov/vuln/detail/CVE-2023-45648) | [GHSA-r6j3-px5g-cq3x](https://github.com/advisories/GHSA-r6j3-px5g-cq3x) | Moderate | 11.0.0-M12, 10.1.14, 9.0.81, 8.5.94 | Apache Tomcat Improper Input Validation vulnerability |
| [CVE-2024-24549](https://nvd.nist.gov/vuln/detail/CVE-2024-24549) | [GHSA-7w75-32cg-r6g2](https://github.com/advisories/GHSA-7w75-32cg-r6g2) | Moderate | 8.5.99, 9.0.86, 10.1.19, 11.0.0-M17 | Apache Tomcat Denial of Service due to improper input validation vulnerability for HTTP/2  |
| [CVE-2025-49124](https://nvd.nist.gov/vuln/detail/CVE-2025-49124) | [GHSA-42wg-hm62-jcwg](https://github.com/advisories/GHSA-42wg-hm62-jcwg) | Moderate | 11.0.8, 10.1.42, 9.0.106 | Apache Tomcat installer for Windows has an untrusted search path vulnerability |
| [CVE-2025-49125](https://nvd.nist.gov/vuln/detail/CVE-2025-49125) | [GHSA-wc4r-xq3c-5cf3](https://github.com/advisories/GHSA-wc4r-xq3c-5cf3) | Moderate | 11.0.8, 10.1.42, 9.0.106 | Apache Tomcat - Security constraint bypass for pre/post-resources |
| [CVE-2025-52434](https://nvd.nist.gov/vuln/detail/CVE-2025-52434) | [GHSA-4j3c-42xv-3f84](https://github.com/advisories/GHSA-4j3c-42xv-3f84) | Moderate | 9.0.107 | Apache Tomcat is vulnerable to resource exhaustion when using the APR/Native connector |
| [CVE-2025-55668](https://nvd.nist.gov/vuln/detail/CVE-2025-55668) | [GHSA-23hv-mwm6-g8jf](https://github.com/advisories/GHSA-23hv-mwm6-g8jf) | Moderate | 11.0.8, 10.1.42, 9.0.106 | Apache Tomcat Session Fixation vulnerability |
| [CVE-2025-66614](https://nvd.nist.gov/vuln/detail/CVE-2025-66614) | [GHSA-fpj8-gq4v-p354](https://github.com/advisories/GHSA-fpj8-gq4v-p354) | Moderate | 11.0.15, 10.1.50, 9.0.113 | Apache Tomcat - Client certificate verification bypass |
| [CVE-2026-25854](https://nvd.nist.gov/vuln/detail/CVE-2026-25854) | [GHSA-9m3c-qcxr-9x87](https://github.com/advisories/GHSA-9m3c-qcxr-9x87) | Moderate | 9.0.116, 10.1.53, 11.0.20 | Apache Tomcat has an Open Redirect vulnerability |
| [CVE-2026-55956](https://nvd.nist.gov/vuln/detail/CVE-2026-55956) | [GHSA-5v3h-fjv2-54fg](https://github.com/advisories/GHSA-5v3h-fjv2-54fg) | Moderate | 11.0.23, 10.1.56, 9.0.119 | Apache Tomcat has an Improper Authorization vulnerability |
| [CVE-2025-46701](https://nvd.nist.gov/vuln/detail/CVE-2025-46701) | [GHSA-h2fw-rfh5-95r3](https://github.com/advisories/GHSA-h2fw-rfh5-95r3) | Low | 9.0.105, 10.1.41, 11.0.7 | Apache Tomcat - CGI security constraint bypass |
| [CVE-2025-55754](https://nvd.nist.gov/vuln/detail/CVE-2025-55754) | [GHSA-vfww-5hm6-hx2j](https://github.com/advisories/GHSA-vfww-5hm6-hx2j) | Low | 11.0.11, 10.1.45, 9.0.109 | Apache Tomcat Vulnerable to Improper Neutralization of Escape, Meta, or Control Sequences |
| [CVE-2025-61795](https://nvd.nist.gov/vuln/detail/CVE-2025-61795) | [GHSA-hgrr-935x-pq79](https://github.com/advisories/GHSA-hgrr-935x-pq79) | Low | 11.0.12, 10.1.47, 9.0.110 | Apache Tomcat Vulnerable to Improper Resource Shutdown or Release |
| [CVE-2026-43514](https://nvd.nist.gov/vuln/detail/CVE-2026-43514) | [GHSA-9m89-8frq-c98c](https://github.com/advisories/GHSA-9m89-8frq-c98c) | Low | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat - AJP secret compared in non-constant time |

### `ch.qos.logback:logback-core` 1.2.6 (8)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2023-6378](https://nvd.nist.gov/vuln/detail/CVE-2023-6378) | [GHSA-vmq6-5m68-f53m](https://github.com/advisories/GHSA-vmq6-5m68-f53m) | High | 1.3.12, 1.4.12, 1.2.13 | logback serialization vulnerability |
| [CVE-2021-42550](https://nvd.nist.gov/vuln/detail/CVE-2021-42550) | [GHSA-668q-qrv7-99fm](https://github.com/advisories/GHSA-668q-qrv7-99fm) | Moderate | 1.2.9 | Deserialization of Untrusted Data in logback |
| [CVE-2024-12798](https://nvd.nist.gov/vuln/detail/CVE-2024-12798) | [GHSA-pr98-23f8-jwxv](https://github.com/advisories/GHSA-pr98-23f8-jwxv) | Moderate | 1.5.13, 1.3.15 | QOS.CH logback-core Expression Language Injection vulnerability |
| [CVE-2025-11226](https://nvd.nist.gov/vuln/detail/CVE-2025-11226) | [GHSA-25qh-j22f-pwp8](https://github.com/advisories/GHSA-25qh-j22f-pwp8) | Moderate | 1.5.19, 1.3.16 | QOS.CH logback-core is vulnerable to Arbitrary Code Execution through file processing |
| [CVE-2024-12801](https://nvd.nist.gov/vuln/detail/CVE-2024-12801) | [GHSA-6v67-2wr5-gvf4](https://github.com/advisories/GHSA-6v67-2wr5-gvf4) | Low | 1.5.13, 1.3.15 | QOS.CH logback-core Server-Side Request Forgery vulnerability |
| [CVE-2026-10532](https://nvd.nist.gov/vuln/detail/CVE-2026-10532) | [GHSA-jhq6-gfmj-v8fx](https://github.com/advisories/GHSA-jhq6-gfmj-v8fx) | Low | 1.5.34 | Logback vulnerable to Object Injection through HardenedObjectInputStream modules |
| [CVE-2026-1225](https://nvd.nist.gov/vuln/detail/CVE-2026-1225) | [GHSA-qqpg-mvqg-649v](https://github.com/advisories/GHSA-qqpg-mvqg-649v) | Low | 1.5.25 | Logback allows an attacker to instantiate classes already present on the class path |
| [CVE-2026-9828](https://nvd.nist.gov/vuln/detail/CVE-2026-9828) | [GHSA-p47f-322f-whfh](https://github.com/advisories/GHSA-p47f-322f-whfh) | Low | 1.5.33 | QOS.CH Sarl logback logback-core has a deserialization of untrusted data vulnerability |

### `ch.qos.logback:logback-classic` 1.2.6 (1)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2023-6378](https://nvd.nist.gov/vuln/detail/CVE-2023-6378) | [GHSA-vmq6-5m68-f53m](https://github.com/advisories/GHSA-vmq6-5m68-f53m) | High | 1.3.12, 1.4.12, 1.2.13 | logback serialization vulnerability |

### `org.springframework.boot:spring-boot` 2.5.6 (2)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2025-22235](https://nvd.nist.gov/vuln/detail/CVE-2025-22235) | [GHSA-rc42-6c7j-7h5r](https://github.com/advisories/GHSA-rc42-6c7j-7h5r) | High | 3.3.11, 3.4.5 | Spring Boot EndpointRequest.to() creates wrong matcher if actuator endpoint is not exposed |
| [CVE-2026-40973](https://nvd.nist.gov/vuln/detail/CVE-2026-40973) | [GHSA-wwpq-f5c3-7hvx](https://github.com/advisories/GHSA-wwpq-f5c3-7hvx) | High | 4.0.6, 3.5.14 | Spring Boot accepts predictable temp directory without ownership verification |

### `org.springframework.boot:spring-boot-autoconfigure` 2.5.6 (1)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2023-20883](https://nvd.nist.gov/vuln/detail/CVE-2023-20883) | [GHSA-xf96-w227-r7c4](https://github.com/advisories/GHSA-xf96-w227-r7c4) | High | 3.0.7, 2.7.12, 2.6.15, 2.5.15 | Spring Boot Welcome Page Denial of Service |

### `org.springframework:spring-expression` 5.3.12 (8)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2023-20863](https://nvd.nist.gov/vuln/detail/CVE-2023-20863) | [GHSA-wxqc-pxw9-g2p8](https://github.com/advisories/GHSA-wxqc-pxw9-g2p8) | High | 6.0.8, 5.3.27, 5.2.24.RELEASE | Spring Framework vulnerable to denial of service |
| [CVE-2026-41849](https://nvd.nist.gov/vuln/detail/CVE-2026-41849) | [GHSA-775g-4xr8-78h8](https://github.com/advisories/GHSA-775g-4xr8-78h8) | High | no fix listed | Spring Framework Denial of Service via Integer Overflow in SpEL Expressions |
| [CVE-2026-41850](https://nvd.nist.gov/vuln/detail/CVE-2026-41850) | [GHSA-r5w3-xv2f-j59q](https://github.com/advisories/GHSA-r5w3-xv2f-j59q) | High | 7.0.8, 6.2.19 | Spring Framework Algorithmic Denial of Service via SpEL Expressions |
| [CVE-2022-22950](https://nvd.nist.gov/vuln/detail/CVE-2022-22950) | [GHSA-558x-2xjg-6232](https://github.com/advisories/GHSA-558x-2xjg-6232) | Moderate | 5.3.17, 5.2.20.RELEASE | Allocation of Resources Without Limits or Throttling in Spring Framework |
| [CVE-2023-20861](https://nvd.nist.gov/vuln/detail/CVE-2023-20861) | [GHSA-564r-hj7v-mcr5](https://github.com/advisories/GHSA-564r-hj7v-mcr5) | Moderate | 6.0.7, 5.3.26, 5.2.23.RELEASE | Spring Framework vulnerable to denial of service via specially crafted SpEL expression |
| [CVE-2024-38808](https://nvd.nist.gov/vuln/detail/CVE-2024-38808) | [GHSA-9cmq-m9j5-mvww](https://github.com/advisories/GHSA-9cmq-m9j5-mvww) | Moderate | 5.3.39 | Spring Framework vulnerable to Denial of Service |
| [CVE-2026-41851](https://nvd.nist.gov/vuln/detail/CVE-2026-41851) | [GHSA-wxpp-56q6-5pcg](https://github.com/advisories/GHSA-wxpp-56q6-5pcg) | Moderate | 7.0.8, 6.2.19 | Spring Framework Denial of Service via Unbounded Cache in SpEL |
| [CVE-2026-41852](https://nvd.nist.gov/vuln/detail/CVE-2026-41852) | [GHSA-9f52-rjqv-25qv](https://github.com/advisories/GHSA-9f52-rjqv-25qv) | Low | 7.0.8, 6.2.19 | Spring Framework Arbitrary Method Invocation in SpEL Expressions |

### `org.springframework:spring-context` 5.3.12 (3)

| CVE | Advisory | Severity | Fixed in | Summary |
|---|---|---|---|---|
| [CVE-2022-22968](https://nvd.nist.gov/vuln/detail/CVE-2022-22968) | [GHSA-g5mm-vmx4-3rg7](https://github.com/advisories/GHSA-g5mm-vmx4-3rg7) | High | 5.3.19, 5.2.21.RELEASE | Improper handling of case sensitivity in Spring Framework |
| [CVE-2024-38820](https://nvd.nist.gov/vuln/detail/CVE-2024-38820) | [GHSA-4gc7-5j7h-4qph](https://github.com/advisories/GHSA-4gc7-5j7h-4qph) | Moderate | 6.1.14 | Spring Framework DataBinder Case Sensitive Match Exception |
| [CVE-2025-22233](https://nvd.nist.gov/vuln/detail/CVE-2025-22233) | [GHSA-4wp7-92pw-q264](https://github.com/advisories/GHSA-4wp7-92pw-q264) | Low | 6.2.7, 6.1.20 | Spring Framework DataBinder Case Sensitive Match Exception |
