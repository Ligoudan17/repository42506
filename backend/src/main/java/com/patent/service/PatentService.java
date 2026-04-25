package com.patent.service;

import com.patent.dto.PatentDTO;
import com.patent.dto.PatentQueryDTO;
import com.patent.entity.Patent;
import com.patent.entity.User;
import com.patent.repository.PatentRepository;
import com.patent.repository.UserRepository;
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

@Service
public class PatentService {

    @Autowired
    private PatentRepository patentRepository;

    @Autowired
    private UserRepository userRepository;

    public PatentDTO getById(Long id) {
        Patent patent = patentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("专利不存在"));
        return toPatentDTO(patent);
    }

    public PatentDTO getByPatentNumber(String patentNumber) {
        Patent patent = patentRepository.findByPatentNumber(patentNumber)
                .orElseThrow(() -> new RuntimeException("专利不存在"));
        return toPatentDTO(patent);
    }

    @Transactional
    public PatentDTO create(PatentDTO patentDTO) {
        if (patentRepository.existsByPatentNumber(patentDTO.getPatentNumber())) {
            throw new RuntimeException("专利号已存在");
        }

        Patent patent = toPatent(patentDTO);
        Patent savedPatent = patentRepository.save(patent);
        return toPatentDTO(savedPatent);
    }

    @Transactional
    public PatentDTO update(Long id, PatentDTO patentDTO) {
        Patent patent = patentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("专利不存在"));

        if (!patent.getPatentNumber().equals(patentDTO.getPatentNumber())) {
            if (patentRepository.existsByPatentNumber(patentDTO.getPatentNumber())) {
                throw new RuntimeException("专利号已存在");
            }
        }

        patent.setPatentNumber(patentDTO.getPatentNumber());
        patent.setTitle(patentDTO.getTitle());
        patent.setSummary(patentDTO.getSummary());
        patent.setDescription(patentDTO.getDescription());
        patent.setClaims(patentDTO.getClaims());
        patent.setApplicant(patentDTO.getApplicant());
        patent.setInventor(patentDTO.getInventor());
        patent.setPatentType(patentDTO.getPatentType());
        patent.setStatus(patentDTO.getStatus());
        patent.setApplicationDate(patentDTO.getApplicationDate());
        patent.setPublicationDate(patentDTO.getPublicationDate());
        patent.setGrantDate(patentDTO.getGrantDate());
        patent.setIpcNumber(patentDTO.getIpcNumber());
        patent.setPriorityNumber(patentDTO.getPriorityNumber());
        patent.setPriorityDate(patentDTO.getPriorityDate());

        if (patentDTO.getAssignedToId() != null) {
            User assignedTo = userRepository.findById(patentDTO.getAssignedToId())
                    .orElseThrow(() -> new RuntimeException("分配的用户不存在"));
            patent.setAssignedTo(assignedTo);
        } else {
            patent.setAssignedTo(null);
        }

        Patent updatedPatent = patentRepository.save(patent);
        return toPatentDTO(updatedPatent);
    }

    @Transactional
    public void delete(Long id) {
        if (!patentRepository.existsById(id)) {
            throw new RuntimeException("专利不存在");
        }
        patentRepository.deleteById(id);
    }

    public Page<PatentDTO> query(PatentQueryDTO queryDTO) {
        Pageable pageable = createPageable(queryDTO);

        Specification<Patent> spec = buildSpecification(queryDTO);
        Page<Patent> patentPage = patentRepository.findAll(spec, pageable);

        return patentPage.map(this::toPatentDTO);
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

    private Specification<Patent> buildSpecification(PatentQueryDTO queryDTO) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(queryDTO.getKeyword())) {
                String keyword = "%" + queryDTO.getKeyword().toLowerCase() + "%";
                Predicate titlePredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")), keyword);
                Predicate summaryPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("summary")), keyword);
                Predicate descriptionPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("description")), keyword);
                Predicate patentNumberPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("patentNumber")), keyword);
                predicates.add(criteriaBuilder.or(
                        titlePredicate, summaryPredicate, descriptionPredicate, patentNumberPredicate));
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
            User user = new User();
            user.setId(dto.getAssignedToId());
            patent.setAssignedTo(user);
        }

        return patent;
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
