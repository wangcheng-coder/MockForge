package com.mockforge.openapi;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name = "mf_api_endpoint")
public class ApiEndpointEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "project_id", nullable = false)
    private Long projectId;
    @Column(nullable = false, length = 16)
    private String method;
    @Column(nullable = false, length = 500)
    private String path;
    @Column(name = "operation_id", length = 200)
    private String operationId;
    @Column(length = 500)
    private String summary;
    @Lob
    @Column(name = "request_schema_json")
    private String requestSchemaJson;
    @Lob
    @Column(name = "response_schema_json")
    private String responseSchemaJson;
    @Lob
    @Column(name = "example_json")
    private String exampleJson;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getOperationId() { return operationId; }
    public void setOperationId(String operationId) { this.operationId = operationId; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getRequestSchemaJson() { return requestSchemaJson; }
    public void setRequestSchemaJson(String requestSchemaJson) { this.requestSchemaJson = requestSchemaJson; }
    public String getResponseSchemaJson() { return responseSchemaJson; }
    public void setResponseSchemaJson(String responseSchemaJson) { this.responseSchemaJson = responseSchemaJson; }
    public String getExampleJson() { return exampleJson; }
    public void setExampleJson(String exampleJson) { this.exampleJson = exampleJson; }
}
