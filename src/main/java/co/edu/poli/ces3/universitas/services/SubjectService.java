package co.edu.poli.ces3.universitas.services;

import co.edu.poli.ces3.universitas.dto.StatusEnum;
import co.edu.poli.ces3.universitas.dto.Subject;
import co.edu.poli.ces3.universitas.repositories.SubjectRepository;
import com.google.gson.JsonObject;

import java.util.Vector;

public class SubjectService {

    private SubjectRepository repository;

    public SubjectService() {
        repository = new SubjectRepository();
    }

    // -------------------------------
    // HASH UTIL
    // -------------------------------
    private String hash(String input) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // -----------------------------------
    // GET ALL
    // -----------------------------------
    public Vector<Subject> find() {
        return repository.findAll();
    }

    // -----------------------------------
    // GET BY ID
    // -----------------------------------
    public Subject findById(String id) {
        String hashedId = hash(id);
        return repository.findById(hashedId);
    }

    // -----------------------------------
    // POST
    // -----------------------------------
    public Subject add(JsonObject jsonSubject) {
        return repository.create(jsonSubject);
    }

    // -----------------------------------
    // PUT
    // -----------------------------------
    public Subject update(JsonObject jsonSubject) {
        String hashedId = hash(jsonSubject.get("id").getAsString());
        Subject existing = repository.findById(hashedId);

        if (existing == null) return null;

        existing.setName(jsonSubject.get("name").getAsString());
        existing.setCode(jsonSubject.get("code").getAsString());
        existing.setDescription(new StringBuilder(jsonSubject.get("description").getAsString()));

        repository.update(existing);
        return existing;
    }

    // -----------------------------------
    // PATCH
    // -----------------------------------
    public Subject patch(JsonObject jsonSubject) {
        String hashedId = hash(jsonSubject.get("id").getAsString());
        Subject existing = repository.findById(hashedId);

        if (existing == null) return null;

        if (jsonSubject.has("name"))
            existing.setName(jsonSubject.get("name").getAsString());

        if (jsonSubject.has("code"))
            existing.setCode(jsonSubject.get("code").getAsString());

        if (jsonSubject.has("description"))
            existing.setDescription(new StringBuilder(jsonSubject.get("description").getAsString()));

        repository.update(existing);
        return existing;
    }

    // -----------------------------------
    // DELETE
    // -----------------------------------
    public Subject delete(String id) {
        String hashedId = hash(id);
        Subject s = repository.findById(hashedId);

        if (s != null) {
            repository.delete(hashedId);
        }

        return s;
    }
}
