package com.mockforge.scenario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "mf_scenario")
public class ScenarioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "project_id", nullable = false)
    private Long projectId;
    @Column(name = "endpoint_id", nullable = false)
    private Long endpointId;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(nullable = false)
    private Integer priority = 100;
    @Column(name = "status_code", nullable = false)
    private Integer statusCode = 200;
    @Column(name = "delay_ms", nullable = false)
    private Integer delayMs = 0;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "response_headers_json", columnDefinition = "text")
    private String responseHeadersJson;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "response_body_json", columnDefinition = "text")
    private String responseBodyJson;
    @Column(nullable = false)
    private Boolean enabled = true;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "match_query_json", columnDefinition = "text")
    private String matchQueryJson;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "match_query_regex_json", columnDefinition = "text")
    private String matchQueryRegexJson;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "match_headers_json", columnDefinition = "text")
    private String matchHeadersJson;
    @Column(name = "sticky_cookie", length = 100)
    private String stickyCookie;
    @Column(name = "rate_limit", nullable = false)
    private Integer rateLimit = 0;
    @Column(name = "max_body_bytes", nullable = false)
    private Integer maxBodyBytes = 0;
    @Column(name = "echo_query", length = 80)
    private String echoQuery;
    @Column(name = "sticky_header", length = 100)
    private String stickyHeader;
    @Column(name = "gzip_body", nullable = false)
    private Boolean gzipBody = false;
    @Column(name = "echo_header", length = 80)
    private String echoHeader;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public Long getEndpointId() { return endpointId; }
    public void setEndpointId(Long endpointId) { this.endpointId = endpointId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }
    public Integer getStatusCode() { return statusCode; }
    public void setStatusCode(Integer statusCode) { this.statusCode = statusCode; }
    public Integer getDelayMs() { return delayMs; }
    public void setDelayMs(Integer delayMs) { this.delayMs = delayMs; }
    public String getResponseHeadersJson() { return responseHeadersJson; }
    public void setResponseHeadersJson(String responseHeadersJson) { this.responseHeadersJson = responseHeadersJson; }
    public String getResponseBodyJson() { return responseBodyJson; }
    public void setResponseBodyJson(String responseBodyJson) { this.responseBodyJson = responseBodyJson; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public String getMatchQueryJson() { return matchQueryJson; }
    public void setMatchQueryJson(String matchQueryJson) { this.matchQueryJson = matchQueryJson; }
    public String getMatchQueryRegexJson() { return matchQueryRegexJson; }
    public void setMatchQueryRegexJson(String matchQueryRegexJson) { this.matchQueryRegexJson = matchQueryRegexJson; }
    public String getMatchHeadersJson() { return matchHeadersJson; }
    public void setMatchHeadersJson(String matchHeadersJson) { this.matchHeadersJson = matchHeadersJson; }
    public String getStickyCookie() { return stickyCookie; }
    public void setStickyCookie(String stickyCookie) { this.stickyCookie = stickyCookie; }
    public Integer getRateLimit() { return rateLimit; }
    public void setRateLimit(Integer rateLimit) { this.rateLimit = rateLimit; }
    public Integer getMaxBodyBytes() { return maxBodyBytes; }
    public void setMaxBodyBytes(Integer maxBodyBytes) { this.maxBodyBytes = maxBodyBytes; }
    public String getEchoQuery() { return echoQuery; }
    public void setEchoQuery(String echoQuery) { this.echoQuery = echoQuery; }
    public String getStickyHeader() { return stickyHeader; }
    public void setStickyHeader(String stickyHeader) { this.stickyHeader = stickyHeader; }
    public Boolean getGzipBody() { return gzipBody; }
    public void setGzipBody(Boolean gzipBody) { this.gzipBody = gzipBody; }
    public String getEchoHeader() { return echoHeader; }
    public void setEchoHeader(String echoHeader) { this.echoHeader = echoHeader; }
}
