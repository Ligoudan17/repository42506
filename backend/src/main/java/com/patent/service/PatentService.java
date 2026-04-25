package com.patent.service;

import com.patent.common.ErrorCode;
import com.patent.dto.PatentDTO;
import com.patent.dto.PatentQueryDTO;
import com.patent.entity.Patent;
import com.patent.entity.User;
import com.patent.exception.BusinessException;
import com.patent.repository.PatentRepository;
import com.patent.repository.UserRepository;
import com.patent.util.ValidationUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class PatentService {

    private static final int MAX_PATENT_NUMBER_LENGTH = 50;
    private static final int MAX_TITLE_LENGTH = 200;
    private static final int MAX_SUMMARY_LENGTH = 500;
    private static final int MAX_APPLICANT_LENGTH = 100;
    private static final int MAX_INVENTOR_LENGTH = 100;
    private static final int MAX_PATENT_TYPE_LENGTH = 50;
    private static final int MAX_STATUS_LENGTH = 50;
    private static final int MAX_IPC_LENGTH = 100;
    private static final int MAX_PRIORITY_NUMBER_LENGTH = 50;

    @Autowired
    private PatentRepository patentRepository;

    @Autowired
    private UserRepository userRepository;

    public PatentDTO getById(Long id) {
        ValidationUtils.positive(id, "专利ID");
        Patent patent = patentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PATENT_NOT_FOUND));
        return toPatentDTO(patent);
    }

    public PatentDTO getByPatentNumber(String patentNumber) {
        ValidationUtils.hasText(patentNumber, "专利号不能为空");
        Patent patent = patentRepository.findByPatentNumber(patentNumber)
                .orElseThrow(() -> new BusinessException(ErrorCode.PATENT_NOT_FOUND));
        return toPatentDTO(patent);
    }

    @Transactional
    public PatentDTO create(PatentDTO patentDTO) {
        validatePatentDTO(patentDTO, true);

        if (patentRepository.existsByPatentNumber(patentDTO.getPatentNumber())) {
            throw new BusinessException(ErrorCode.PATENT_NUMBER_EXISTS);
        }

        Patent patent = toPatent(patentDTO);
        Patent savedPatent = patentRepository.save(patent);
        log.info("创建专利成功: patentId={}, patentNumber={}", savedPatent.getId(), savedPatent.getPatentNumber());
        return toPatentDTO(savedPatent);
    }

    @Transactional
    public PatentDTO update(Long id, PatentDTO patentDTO) {
        ValidationUtils.positive(id, "专利ID");
        validatePatentDTO(patentDTO, false);

        Patent patent = patentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PATENT_NOT_FOUND));

        if (!patent.getPatentNumber().equals(patentDTO.getPatentNumber())) {
            if (patentRepository.existsByPatentNumber(patentDTO.getPatentNumber())) {
                throw new BusinessException(ErrorCode.PATENT_NUMBER_EXISTS);
            }
        }

        updatePatentFromDTO(patent, patentDTO);
        Patent updatedPatent = patentRepository.save(patent);
        log.info("更新专利成功: patentId={}", updatedPatent.getId());
        return toPatentDTO(updatedPatent);
    }

    @Transactional
    public void delete(Long id) {
        ValidationUtils.positive(id, "专利ID");
        if (!patentRepository.existsById(id)) {
            throw new BusinessException(ErrorCode.PATENT_NOT_FOUND);
        }
        patentRepository.deleteById(id);
        log.info("删除专利成功: patentId={}", id);
    }

    public Page<PatentDTO> query(PatentQueryDTO queryDTO) {
        validatePatentQueryDTO(queryDTO);
        Pageable pageable = createPageable(queryDTO);

        Specification<Patent> spec = buildSpecification(queryDTO);
        Page<Patent> patentPage = patentRepository.findAll(spec, pageable);

        log.debug("专利查询: page={}, size={}, total={}", 
                queryDTO.getPage(), queryDTO.getSize(), patentPage.getTotalElements());

        return patentPage.map(this::toPatentDTO);
    }

    private void validatePatentDTO(PatentDTO dto, boolean isCreate) {
        ValidationUtils.hasText(dto.getPatentNumber(), ErrorCode.PATENT_NUMBER_EMPTY);
        ValidationUtils.hasText(dto.getTitle(), ErrorCode.PATENT_TITLE_EMPTY);
        ValidationUtils.hasText(dto.getPatentType(), ErrorCode.PATENT_TYPE_EMPTY);
        ValidationUtils.hasText(dto.getStatus(), ErrorCode.PATENT_STATUS_EMPTY);

        ValidationUtils.maxLength(dto.getPatentNumber(), MAX_PATENT_NUMBER_LENGTH, "专利号");
        ValidationUtils.maxLength(dto.getTitle(), MAX_TITLE_LENGTH, "专利名称");
        ValidationUtils.maxLength(dto.getSummary(), MAX_SUMMARY_LENGTH, "摘要");
        ValidationUtils.maxLength(dto.getApplicant(), MAX_APPLICANT_LENGTH, "申请人");
        ValidationUtils.maxLength(dto.getInventor(), MAX_INVENTOR_LENGTH, "发明人");
        ValidationUtils.maxLength(dto.getPatentType(), MAX_PATENT_TYPE_LENGTH, "专利类型");
        ValidationUtils.maxLength(dto.getStatus(), MAX_STATUS_LENGTH, "状态");
        ValidationUtils.maxLength(dto.getIpcNumber(), MAX_IPC_LENGTH, "IPC号");
        ValidationUtils.maxLength(dto.getPriorityNumber(), MAX_PRIORITY_NUMBER_LENGTH, "优先权号");

        if (dto.getAssignedToId() != null && dto.getAssignedToId() <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "分配的用户ID必须是正整数");
        }
    }

    private void validatePatentQueryDTO(PatentQueryDTO queryDTO) {
        if (queryDTO.getPage() == null || queryDTO.getPage() <= 0) {
            queryDTO.setPage(1);
        }
        if (queryDTO.getSize() == null || queryDTO.getSize() <= 0) {
            queryDTO.setSize(10);
        }
        if (queryDTO.getSize() > 100) {
            queryDTO.setSize(100);
        }
    }

    private Pageable createPageable(PatentQueryDTO queryDTO) {
        int page = Math.max(0, queryDTO.getPage() - 1);
        int size = Math.max(1, Math.min(100, queryDTO.getSize()));

        Sort.Direction direction = "asc".equalsIgnoreCase(queryDTO.getSortOrder())
                ? Sort.Direction.ASC : Sort.Direction.DESC;

        String sortBy = StringUtils.hasText(queryDTO.getSortBy())
                ? queryDTO.getSortBy() : "createTime";

        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }

    /**
     * 构建查询条件
     * 注意：使用 LIKE '%keyword%' 进行模糊匹配在大数据量时存在性能问题
     * 建议：
     * 1. 为经常查询的字段创建索引
     * 2. 数据量较大时考虑集成 Elasticsearch 进行全文检索
     * 3. 限制关键词最小长度，避免过宽的模糊匹配
     */
    private Specification<Patent> buildSpecification(PatentQueryDTO queryDTO) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(queryDTO.getKeyword())) {
                String keyword = queryDTO.getKeyword().trim().toLowerCase();
                if (keyword.length() < 2) {
                    log.warn("关键词长度过短，可能导致性能问题: keyword={}", keyword);
                }

                String likeKeyword = "%" + keyword + "%";
                Predicate titlePredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")), likeKeyword);
                Predicate summaryPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("summary")), likeKeyword);
                Predicate patentNumberPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("patentNumber")), likeKeyword);

                predicates.add(criteriaBuilder.or(
                        titlePredicate, summaryPredicate, patentNumberPredicate));
            }

            if (StringUtils.hasText(queryDTO.getPatentNumber())) {
                predicates.add(criteriaBuilder.like(
                        root.get("patentNumber"), "%" + queryDTO.getPatentNumber() + "%"));
            }

            if (StringUtils.hasText(queryDTO.getTitle())) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")),
                        "%" + queryDTO.getTitle().toLowerCase() + "%"));
            }

            if (StringUtils.hasText(queryDTO.getApplicant())) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("applicant")),
                        "%" + queryDTO.getApplicant().toLowerCase() + "%"));
            }

            if (StringUtils.hasText(queryDTO.getInventor())) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("inventor")),
                        "%" + queryDTO.getInventor().toLowerCase() + "%"));
            }

            if (StringUtils.hasText(queryDTO.getPatentType())) {
                predicates.add(criteriaBuilder.equal(root.get("patentType"), queryDTO.getPatentType()));
            }

            if (StringUtils.hasText(queryDTO.getStatus())) {
                predicates.add(criteriaBuilder.equal(root.get("status"), queryDTO.getStatus()));
            }

            if (StringUtils.hasText(queryDTO.getIpcNumber())) {
                predicates.add(criteriaBuilder.like(
                        root.get("ipcNumber"), "%" + queryDTO.getIpcNumber() + "%"));
            }

            if (queryDTO.getApplicationDateStart() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("applicationDate"), queryDTO.getApplicationDateStart()));
            }

            if (queryDTO.getApplicationDateEnd() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("applicationDate"), queryDTO.getApplicationDateEnd()));
            }

            if (queryDTO.getAssignedToId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("assignedTo").get("id"), queryDTO.getAssignedToId()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * 将 DTO 转换为实体
     * 注意：对于用户关联，使用 getReferenceById 获取代理对象，避免不必要的数据库查询
     * 但会先验证用户是否存在，确保数据完整性
     */
    private Patent toPatent(PatentDTO dto) {
        Patent patent = new Patent();
        patent.setPatentNumber(dto.getPatentNumber());
        patent.setTitle(dto.getTitle());
        patent.setSummary(dto.getSummary());
        patent.setDescription(dto.getDescription());
        patent.setClaims(dto.getClaims());
        patent.setApplicant(dto.getApplicant());
        patent.setInventor(dto.getInventor());
        patent.setPatentType(dto.getPatentType());
        patent.setStatus(dto.getStatus());
        patent.setApplicationDate(dto.getApplicationDate());
        patent.setPublicationDate(dto.getPublicationDate());
        patent.setGrantDate(dto.getGrantDate());
        patent.setIpcNumber(dto.getIpcNumber());
        patent.setPriorityNumber(dto.getPriorityNumber());
        patent.setPriorityDate(dto.getPriorityDate());

        if (dto.getAssignedToId() != null) {
            if (!userRepository.existsById(dto.getAssignedToId())) {
                throw new BusinessException(ErrorCode.ASSIGNED_USER_NOT_FOUND);
            }
            User user = userRepository.getReferenceById(dto.getAssignedToId());
            patent.setAssignedTo(user);
        }

        return patent;
    }

    private void updatePatentFromDTO(Patent patent, PatentDTO dto) {
        patent.setPatentNumber(dto.getPatentNumber());
        patent.setTitle(dto.getTitle());
        patent.setSummary(dto.getSummary());
        patent.setDescription(dto.getDescription());
        patent.setClaims(dto.getClaims());
        patent.setApplicant(dto.getApplicant());
        patent.setInventor(dto.getInventor());
        patent.setPatentType(dto.getPatentType());
        patent.setStatus(dto.getStatus());
        patent.setApplicationDate(dto.getApplicationDate());
        patent.setPublicationDate(dto.getPublicationDate());
        patent.setGrantDate(dto.getGrantDate());
        patent.setIpcNumber(dto.getIpcNumber());
        patent.setPriorityNumber(dto.getPriorityNumber());
        patent.setPriorityDate(dto.getPriorityDate());

        if (dto.getAssignedToId() != null) {
            if (!userRepository.existsById(dto.getAssignedToId())) {
                throw new BusinessException(ErrorCode.ASSIGNED_USER_NOT_FOUND);
            }
            User assignedTo = userRepository.getReferenceById(dto.getAssignedToId());
            patent.setAssignedTo(assignedTo);
        } else {
            patent.setAssignedTo(null);
        }
    }

    private PatentDTO toPatentDTO(Patent patent) {
        PatentDTO dto = new PatentDTO();
        dto.setId(patent.getId());
        dto.setPatentNumber(patent.getPatentNumber());
        dto.setTitle(patent.getTitle());
        dto.setSummary(patent.getSummary());
        dto.setDescription(patent.getDescription());
        dto.setClaims(patent.getClaims());
        dto.setApplicant(patent.getApplicant());
        dto.setInventor(patent.getInventor());
        dto.setPatentType(patent.getPatentType());
        dto.setStatus(patent.getStatus());
        dto.setApplicationDate(patent.getApplicationDate());
        dto.setPublicationDate(patent.getPublicationDate());
        dto.setGrantDate(patent.getGrantDate());
        dto.setIpcNumber(patent.getIpcNumber());
        dto.setPriorityNumber(patent.getPriorityNumber());
        dto.setPriorityDate(patent.getPriorityDate());
        dto.setCreateTime(patent.getCreateTime());
        dto.setUpdateTime(patent.getUpdateTime());

        if (patent.getAssignedTo() != null) {
            dto.setAssignedToId(patent.getAssignedTo().getId());
            dto.setAssignedToName(patent.getAssignedTo().getRealName());
        }

        return dto;
    }
}
