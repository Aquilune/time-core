package com.timecore.modules.profile.model;

public class ProfileItemDTO {
    private String id;
    private ProfileItemType type;
    private String title;
    private String description;
    private String tag;
    private Integer sortOrder;
    private Boolean visible;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public ProfileItemType getType() { return type; }
    public void setType(ProfileItemType type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Boolean getVisible() { return visible; }
    public void setVisible(Boolean visible) { this.visible = visible; }
}
