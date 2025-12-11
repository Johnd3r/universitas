package co.edu.poli.ces3.universitas.servlets;

import co.edu.poli.ces3.universitas.dto.Subject;
import co.edu.poli.ces3.universitas.services.SubjectService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Vector;


@WebServlet(name = "subjectServlet", value = "/subject")
public class SubjectServlet extends MyServlet {
    private SubjectService service;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        super.init();
        service = new SubjectService();
        gson = new GsonBuilder().create();
    }//FUNCION HASH
    private String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(input.getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : encoded) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return "ERROR";
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        String id = req.getParameter("id");

        if (id == null) {
            // GET all
            Vector<Subject> list = service.find();

            JsonObject response = new JsonObject();
            response.add("subjects", gson.toJsonTree(list));
            response.addProperty("hash", hash("GET_ALL"));

            resp.getWriter().write(response.toString());
            return;
        }
    }

@Override
protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setContentType("application/json");

    JsonObject body = gson.fromJson(req.getReader(), JsonObject.class);
    Subject s = service.add(body);

    JsonObject response = gson.toJsonTree(s).getAsJsonObject();
    response.addProperty("hash", hash("POST_" + s.getId()));

    resp.getWriter().write(response.toString());
}

    // ============== PUT (update) ==============
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        JsonObject body = gson.fromJson(req.getReader(), JsonObject.class);
        Subject updated = service.update(body);

        if (updated == null) {
            resp.setStatus(404);
            resp.getWriter().write("{\"error\":\"Not found\"}");
            return;
        }

        JsonObject response = gson.toJsonTree(updated).getAsJsonObject();
        response.addProperty("hash", hash("PUT_" + updated.getId()));

        resp.getWriter().write(response.toString());
    }


    // ============== PATCH (partial update) ==============
    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        JsonObject body = gson.fromJson(req.getReader(), JsonObject.class);
        Subject updated = service.patch(body);

        if (updated == null) {
            resp.setStatus(404);
            resp.getWriter().write("{\"error\":\"Not found\"}");
            return;
        }

        JsonObject response = gson.toJsonTree(updated).getAsJsonObject();
        response.addProperty("hash", hash("PATCH_" + updated.getId()));

        resp.getWriter().write(response.toString());
    }
    // ============== DELETE ==============
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        String id = req.getParameter("id");

        if (id == null) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"Missing id\"}");
            return;
        }

        Subject deleted = service.delete(id);
        if (deleted == null) {
            resp.setStatus(404);
            resp.getWriter().write("{\"error\":\"Not found\"}");
            return;
        }

        JsonObject response = gson.toJsonTree(deleted).getAsJsonObject();
        response.addProperty("hash", hash("DELETE_" + id));

        resp.getWriter().write(response.toString());
    }
}
