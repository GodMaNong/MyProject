package com.apexinfo.livecloud.server.plugins.product.ai.agent.model;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName RoleResponse
 * @date 2025/2/21 9:32
 * @Description: todo
 */
public class RoleResponse {
    private RoleModel role;
    private List<RoleModel> roleModels;

    private List<TagAgent> tags;
    public RoleResponse() {
    }

    public RoleResponse(RoleModel roleModel, List<RoleModel> roleModels) {
        this.role = roleModel;
        this.roleModels = roleModels;
    }

    public RoleResponse(RoleModel roleModel, List<RoleModel> roleModels, List<TagAgent> tags) {
        this.role = roleModel;
        this.roleModels = roleModels;
        this.tags = tags;
    }

    public RoleModel getRole() {
        return role;
    }

    public void setRole(RoleModel roleModel) {
        this.role = roleModel;
    }

    public List<RoleModel> getRoleModels() {
        return roleModels;
    }

    public void setRoleModels(List<RoleModel> roleModels) {
        this.roleModels = roleModels;
    }

    public List<TagAgent> getTags() {
        return tags;
    }

    public void setTags(List<TagAgent> tags) {
        this.tags = tags;
    }
}
