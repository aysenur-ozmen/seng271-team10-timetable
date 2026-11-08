public class SpecialRequest {
    private String id;
    private String targetId;
    private String type;
    private String value;
    private String classification;

    public SpecialRequest(String id, String targetId, String type, String value, String classification) {
        this.id = id;
        this.targetId = targetId;
        this.type = type;
        this.value = value;
        this.classification = classification;
    }

    public String getId() {
        return id;
    }

    public String getTargetId() {
        return targetId;
    }

    public String getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public String getClassification() {
        return classification;
    }

    public boolean isMandatory() {
        return "MANDATORY".equalsIgnoreCase(classification);
    }
}
