package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.InteractionDao;
import com.example.studentfood.data.local.entity.InteractionEntity;
import com.example.studentfood.data.local.mapper.InteractionMapper;
import com.example.studentfood.domain.model.Interaction;

import java.util.ArrayList;
import java.util.List;

public class InteractionRepository {

    private final InteractionDao dao;

    public InteractionRepository(InteractionDao dao) {
        this.dao = dao;
    }

    // ========================== INSERT ==========================

    public void insert(Interaction interaction) {
        dao.insert(InteractionMapper.toEntity(interaction));
    }

    public void insertAll(List<Interaction> list) {
        List<InteractionEntity> entities = new ArrayList<>();
        for (Interaction i : list) {
            entities.add(InteractionMapper.toEntity(i));
        }
        dao.insertAll(entities);
    }

    // ========================== GET ==========================

    public Interaction getById(String id) {
        return InteractionMapper.toDomain(dao.getById(id));
    }

    public List<Interaction> getByUser(String userId) {
        List<Interaction> result = new ArrayList<>();
        for (InteractionEntity e : dao.getByUser(userId)) {
            result.add(InteractionMapper.toDomain(e));
        }
        return result;
    }

    public List<Interaction> getByUserAndType(String userId, String refType) {
        List<Interaction> result = new ArrayList<>();
        for (InteractionEntity e : dao.getByUserAndType(userId, refType)) {
            result.add(InteractionMapper.toDomain(e));
        }
        return result;
    }

    // ========================== CHECK ==========================

    public boolean isInteracted(
            String userId,
            String refId,
            String refType,
            String interactionType
    ) {
        return dao.isInteracted(userId, refId, refType, interactionType);
    }

    public int checkExists(
            String userId,
            String refId,
            String refType,
            String interactionType
    ) {
        return dao.checkExists(userId, refId, refType, interactionType);
    }

    // ========================== COUNT ==========================

    public int countByTarget(String refId, String refType, String type) {
        return dao.countByTarget(refId, refType, type);
    }

    public int countAllByTarget(String refId, String refType) {
        return dao.countAllByTarget(refId, refType);
    }

    // ========================== TOGGLE LIKE (CORE LOGIC) ==========================

    public void toggleLike(String userId, String refId, String refType) {
        String type = Interaction.InteractionType.LIKE.name();

        if (dao.isInteracted(userId, refId, refType, type)) {
            dao.deleteInteraction(userId, refId, refType, type);
        } else {
            Interaction interaction = new Interaction();
            interaction.setInteractionId(generateId(userId, refId, type));
            interaction.setUserId(userId);
            interaction.setRefId(refId);
            interaction.setRefType(Interaction.RefType.fromString(refType));
            interaction.setInteractionType(Interaction.InteractionType.LIKE);

            dao.insert(InteractionMapper.toEntity(interaction));
        }
    }

    // ========================== TOGGLE SAVE ==========================

    public void toggleSave(String userId, String refId, String refType) {
        String type = Interaction.InteractionType.SAVE.name();

        if (dao.isInteracted(userId, refId, refType, type)) {
            dao.deleteInteraction(userId, refId, refType, type);
        } else {
            Interaction interaction = new Interaction();
            interaction.setInteractionId(generateId(userId, refId, type));
            interaction.setUserId(userId);
            interaction.setRefId(refId);
            interaction.setRefType(Interaction.RefType.fromString(refType));
            interaction.setInteractionType(Interaction.InteractionType.SAVE);

            dao.insert(InteractionMapper.toEntity(interaction));
        }
    }

    // ========================== VIEW (AUTO INSERT, NO TOGGLE) ==========================

    public void addView(String userId, String refId, String refType) {
        String type = Interaction.InteractionType.VIEW.name();

        // tránh spam view duplicate
        if (dao.isInteracted(userId, refId, refType, type)) {
            dao.updateTime(generateId(userId, refId, type), System.currentTimeMillis());
        } else {
            Interaction interaction = new Interaction();
            interaction.setInteractionId(generateId(userId, refId, type));
            interaction.setUserId(userId);
            interaction.setRefId(refId);
            interaction.setRefType(Interaction.RefType.fromString(refType));
            interaction.setInteractionType(Interaction.InteractionType.VIEW);

            dao.insert(InteractionMapper.toEntity(interaction));
        }
    }

    // ========================== DELETE ==========================

    public void deleteById(String id) {
        dao.deleteById(id);
    }

    public void deleteInteraction(
            String userId,
            String refId,
            String refType,
            String interactionType
    ) {
        dao.deleteInteraction(userId, refId, refType, interactionType);
    }

    public void deleteAll() {
        dao.deleteAll();
    }

    // ========================== UPDATE ==========================

    public void update(Interaction interaction) {
        dao.update(InteractionMapper.toEntity(interaction));
    }

    // ========================== ID GENERATOR ==========================

    private String generateId(String userId, String refId, String type) {
        return userId + "_" + refId + "_" + type;
    }
}