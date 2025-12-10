package co.edu.poli.ces3.universitas.services;

import co.edu.poli.ces3.universitas.dto.StatusEnum;
import co.edu.poli.ces3.universitas.dto.Subject;
import co.edu.poli.ces3.universitas.repositories.SubjectRepository;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Vector;

public class SubjectService {

    private Vector<Subject> subjects;
    private SubjectRepository repository;

    public SubjectService(){
        subjects = new Vector();
        subjects.add(new Subject("APL-123",new StringBuilder("CES3")));
        subjects.add(new Subject("DT-13",new StringBuilder("Base de dato 2")));

        repository =  new SubjectRepository();
    }

    public Vector<Subject> find(){
        return this.subjects;
    }

    public Subject findById(String id){
        return subjects.stream()
                .filter(subject -> subject.getId().toString().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Subject add(JsonObject jsonSubject){
        Subject subject = repository.create(jsonSubject);
        return subject;
    }
    public Subject update(JsonObject jsonSubject){
        //Se valida la existencia del Subject
        Subject existing = repository.findById(jsonSubject.get("id").getAsString());

        if (existing == null) return null;

        existing.setName(jsonSubject.get("name").getAsString());
        existing.setCode(jsonSubject.get("code").getAsString());
        existing.setDescription(new StringBuilder(jsonSubject.get("description").getAsString()));

        repository.update(existing);

        return existing;
    }

    public Subject patch(JsonObject jsonSubject){
        //Se valida la existencia del Subject
        Subject existing = repository.findById(jsonSubject.get("id").getAsString());

        if (existing == null) return null;

        if (jsonSubject.has("name")) existing.setName(jsonSubject.get("name").getAsString());
        if (jsonSubject.has("code")) existing.setCode(jsonSubject.get("code").getAsString());
        if (jsonSubject.has("description"))
            existing.setDescription(new StringBuilder(jsonSubject.get("description").getAsString()));

        repository.update(existing);

        return existing;
    }

    public Subject delete(String id){
        Subject s = repository.findById(id);
        if (s != null){
            repository.delete(id);
        }
        return s;
    }
}
