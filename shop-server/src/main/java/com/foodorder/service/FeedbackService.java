package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodorder.common.BusinessException;
import com.foodorder.common.PageResult;
import com.foodorder.dto.request.FeedbackProcessRequest;
import com.foodorder.dto.request.FeedbackSubmitRequest;
import com.foodorder.dto.response.FeedbackVO;
import com.foodorder.entity.Feedback;
import com.foodorder.entity.Product;
import com.foodorder.entity.User;
import com.foodorder.mapper.FeedbackMapper;
import com.foodorder.mapper.ProductMapper;
import com.foodorder.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackMapper feedbackMapper;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;

    public Feedback submit(Long userId, FeedbackSubmitRequest request) {
        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        if (request.getProductId() != null) {
            Product product = productMapper.selectById(request.getProductId());
            if (product == null) {
                throw new BusinessException("反馈的商品不存在");
            }
            feedback.setProductId(product.getId());
            feedback.setProductName(product.getName());
        }
        feedback.setContent(request.getContent().trim());
        feedback.setContact(StringUtils.hasText(request.getContact()) ? request.getContact().trim() : null);
        feedback.setStatus("PENDING");
        feedback.setCreatedAt(LocalDateTime.now());
        feedback.setUpdatedAt(LocalDateTime.now());
        feedbackMapper.insert(feedback);
        return feedback;
    }

    public PageResult<FeedbackVO> pageFeedbacks(int page, int size, String status, String keyword) {
        Page<Feedback> p = new Page<>(page, size);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<Feedback>()
                .orderByDesc(Feedback::getCreatedAt);
        if (StringUtils.hasText(status)) {
            wrapper.eq(Feedback::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Feedback::getContent, keyword).or().like(Feedback::getProductName, keyword));
        }
        Page<Feedback> result = feedbackMapper.selectPage(p, wrapper);
        List<Feedback> records = result.getRecords();
        Map<Long, User> userMap = loadUserMap(records);
        List<FeedbackVO> vos = new ArrayList<>();
        for (Feedback f : records) {
            vos.add(toVo(f, userMap.get(f.getUserId())));
        }
        return new PageResult<>(vos, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public void process(Long id, FeedbackProcessRequest request) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            throw new BusinessException("反馈不存在");
        }
        if (!"PENDING".equals(request.getStatus()) && !"PROCESSED".equals(request.getStatus())) {
            throw new BusinessException("无效的状态");
        }
        feedback.setStatus(request.getStatus());
        feedback.setAdminReply(StringUtils.hasText(request.getAdminReply()) ? request.getAdminReply().trim() : null);
        feedback.setUpdatedAt(LocalDateTime.now());
        feedbackMapper.updateById(feedback);
    }

    public void delete(Long id) {
        if (feedbackMapper.selectById(id) == null) {
            throw new BusinessException("反馈不存在");
        }
        feedbackMapper.deleteById(id);
    }

    private Map<Long, User> loadUserMap(List<Feedback> records) {
        List<Long> userIds = records.stream().map(Feedback::getUserId).distinct().collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return Map.of();
        }
        List<User> users = userMapper.selectBatchIds(userIds);
        return users.stream().collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
    }

    private FeedbackVO toVo(Feedback f, User user) {
        FeedbackVO vo = new FeedbackVO();
        vo.setId(f.getId());
        vo.setUserId(f.getUserId());
        vo.setUserNickname(user != null ? user.getNickname() : null);
        vo.setUserPhone(user != null ? user.getPhone() : null);
        vo.setProductId(f.getProductId());
        vo.setProductName(f.getProductName());
        vo.setContent(f.getContent());
        vo.setContact(f.getContact());
        vo.setStatus(f.getStatus());
        vo.setAdminReply(f.getAdminReply());
        vo.setCreatedAt(f.getCreatedAt());
        vo.setUpdatedAt(f.getUpdatedAt());
        return vo;
    }
}
