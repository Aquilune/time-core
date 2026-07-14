package com.timecore.modules.profile.service;

import com.timecore.modules.profile.model.PersonalProfileEntity;
import com.timecore.modules.profile.model.ProfileDTO;
import com.timecore.modules.profile.model.ProfileItemDTO;
import com.timecore.modules.profile.model.ProfileItemEntity;
import com.timecore.modules.profile.model.ProfileItemType;
import com.timecore.modules.profile.model.UpdateProfileRequest;
import com.timecore.modules.profile.repository.PersonalProfileRepository;
import com.timecore.modules.profile.repository.ProfileItemRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final PersonalProfileRepository profileRepository;
    private final ProfileItemRepository itemRepository;

    public ProfileService(PersonalProfileRepository profileRepository, ProfileItemRepository itemRepository) {
        this.profileRepository = profileRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ProfileDTO getProfile() {
        PersonalProfileEntity profile = getOrCreateProfile();
        return toDTO(profile, itemRepository.findAllByOrderByTypeAscSortOrderAscIdAsc());
    }

    @Transactional
    public ProfileDTO updateProfile(UpdateProfileRequest request) {
        PersonalProfileEntity profile = getOrCreateProfile();
        fillProfile(profile, request);
        profileRepository.save(profile);

        itemRepository.deleteAllInBatch();
        if (request.getItems() != null) {
            List<ProfileItemEntity> items = request.getItems().stream()
                    .map(this::toEntity)
                    .collect(Collectors.toList());
            itemRepository.saveAll(items);
        }

        return getProfile();
    }

    private PersonalProfileEntity getOrCreateProfile() {
        return profileRepository.findAll().stream()
                .findFirst()
                .orElseGet(this::createDefaultProfile);
    }

    private PersonalProfileEntity createDefaultProfile() {
        PersonalProfileEntity profile = new PersonalProfileEntity();
        profile.setDisplayName("你的名字");
        profile.setHeadline("正在认真建设自己的人");
        profile.setGender("未设置");
        profile.setAge("年轻");
        profile.setPhone("待补充");
        profile.setEmail("yourname@example.com");
        profile.setOrganization("学校或公司");
        profile.setLocation("中国");
        profile.setRole("全栈学习者 / 时间管理实践者");
        profile.setDegree("持续学习中");
        profile.setEducation("持续学习中");
        profile.setBio("这里是一个用于整理自我介绍、成长证据和阶段目标的个人主页。它不只展示结果，也记录你如何一步步把自己建设起来。");
        profile.setVision("成为一个有稳定执行力、清晰表达力和持续创造力的人。");
        profile.setCurrentFocus("完成日程管理、每日任务、个人主页和社区分享的完整闭环。");
        profile.setLongTermGoal("形成自己的作品集、学习方法和可公开展示的成长路径。");
        profile.setConfidenceNote("你不需要一次证明所有事情。每天完成一点、记录一点、展示一点，信心会慢慢变成事实。");
        PersonalProfileEntity saved = profileRepository.save(profile);
        itemRepository.saveAll(defaultItems());
        return saved;
    }

    private List<ProfileItemEntity> defaultItems() {
        List<ProfileItemEntity> items = new ArrayList<>();
        items.add(item(ProfileItemType.GOAL, "完成 Time Core 第一版", "把日程、每日任务、个人主页、社区分享都做成能真实使用的功能。", "近期目标", 1));
        items.add(item(ProfileItemType.GOAL, "建立稳定学习节奏", "每天保留固定时间学习后端、前端和项目复盘。", "习惯目标", 2));
        items.add(item(ProfileItemType.STRENGTH, "愿意持续迭代", "能在反馈里发现问题，并一步步把功能补完整。", "核心优势", 1));
        items.add(item(ProfileItemType.SKILL, "React + TypeScript", "能够拆分页面、组件、Hook 和 API 调用。", "前端", 1));
        items.add(item(ProfileItemType.SKILL, "Spring Boot", "理解 Controller、Service、Repository、Entity 的基本协作。", "后端", 2));
        items.add(item(ProfileItemType.SHOWCASE, "日程管理模块", "已经实现前后端联调、PostgreSQL 存储和每日任务提醒。", "项目成果", 1));
        items.add(item(ProfileItemType.MILESTONE, "从静态页面走向真实系统", "完成前端展示、后端接口、数据库存储之间的连接。", "成长记录", 1));
        items.add(item(ProfileItemType.AFFIRMATION, "我正在变得更清楚", "我的目标、节奏和作品会随着持续实践变得越来越具体。", "自我肯定", 1));
        return items;
    }

    private ProfileItemEntity item(ProfileItemType type, String title, String description, String tag, int sortOrder) {
        ProfileItemEntity item = new ProfileItemEntity();
        item.setType(type);
        item.setTitle(title);
        item.setDescription(description);
        item.setTag(tag);
        item.setSortOrder(sortOrder);
        item.setVisible(true);
        return item;
    }

    private void fillProfile(PersonalProfileEntity profile, UpdateProfileRequest request) {
        profile.setDisplayName(request.getDisplayName());
        profile.setHeadline(request.getHeadline());
        profile.setGender(request.getGender());
        profile.setAge(request.getAge());
        profile.setPhone(request.getPhone());
        profile.setEmail(request.getEmail());
        profile.setOrganization(request.getOrganization());
        profile.setLocation(request.getLocation());
        profile.setRole(request.getRole());
        profile.setDegree(request.getDegree());
        profile.setEducation(request.getEducation());
        profile.setBio(request.getBio());
        profile.setVision(request.getVision());
        profile.setCurrentFocus(request.getCurrentFocus());
        profile.setLongTermGoal(request.getLongTermGoal());
        profile.setConfidenceNote(request.getConfidenceNote());
    }

    private ProfileItemEntity toEntity(ProfileItemDTO dto) {
        ProfileItemEntity entity = new ProfileItemEntity();
        entity.setType(dto.getType());
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setTag(dto.getTag());
        entity.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        entity.setVisible(dto.getVisible() == null || dto.getVisible());
        return entity;
    }

    private ProfileDTO toDTO(PersonalProfileEntity profile, List<ProfileItemEntity> items) {
        ProfileDTO dto = new ProfileDTO();
        dto.setId(String.valueOf(profile.getId()));
        dto.setDisplayName(profile.getDisplayName());
        dto.setHeadline(profile.getHeadline());
        dto.setGender(profile.getGender());
        dto.setAge(profile.getAge());
        dto.setPhone(profile.getPhone());
        dto.setEmail(profile.getEmail());
        dto.setOrganization(profile.getOrganization());
        dto.setLocation(profile.getLocation());
        dto.setRole(profile.getRole());
        dto.setDegree(profile.getDegree());
        dto.setEducation(profile.getEducation());
        dto.setBio(profile.getBio());
        dto.setVision(profile.getVision());
        dto.setCurrentFocus(profile.getCurrentFocus());
        dto.setLongTermGoal(profile.getLongTermGoal());
        dto.setConfidenceNote(profile.getConfidenceNote());
        dto.setItems(items.stream().map(this::toDTO).collect(Collectors.toList()));
        return dto;
    }

    private ProfileItemDTO toDTO(ProfileItemEntity entity) {
        ProfileItemDTO dto = new ProfileItemDTO();
        dto.setId(String.valueOf(entity.getId()));
        dto.setType(entity.getType());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setTag(entity.getTag());
        dto.setSortOrder(entity.getSortOrder());
        dto.setVisible(entity.getVisible());
        return dto;
    }
}
