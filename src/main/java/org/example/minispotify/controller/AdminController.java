package org.example.minispotify.controller;

import jakarta.servlet.http.HttpSession;
import org.example.minispotify.model.Cancion;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Controller
@RequestMapping("/admin")
public class AdminController {

    public static final String ATTR_CANCIONES = "cancionesAdmin";
    public static final String ATTR_COUNTER = "cancionIdSeq";

    @GetMapping("")
    public String dashboard(Model model, HttpSession session) {
        //asegurar lista en sesion
        getCanciones(session);
        return "admin/dashboard";
    }

    @GetMapping("/canciones")
    public String listar(Model model, HttpSession session) {
        model.addAttribute("listaCanciones", getCanciones(session));
        model.addAttribute("nuevaCancion", new Cancion());
        return "admin/canciones";
    }

    @PostMapping("/canciones/guardar")
    public String guardar(@ModelAttribute("nuevaCancion") Cancion cancion,
                          HttpSession session) {
        if (cancion.getNombre() == null || cancion.getNombre().isBlank()
                || cancion.getArtista() == null || cancion.getArtista().isBlank()) {
            return "redirect:/admin/canciones";
        }

        List<Cancion> lista = getCanciones(session);
        long id = nextId(session);
        cancion.setId(id);
        lista.add(cancion);

        session.setAttribute(ATTR_CANCIONES, lista);

        return "redirect:/admin/canciones";
    }

    @GetMapping("/canciones/eliminar/{id}")
    public String eliminar(@PathVariable Long id, HttpSession session) {
        List<Cancion> lista = getCanciones(session);
        lista.removeIf(c -> c.getId() != null && c.getId().equals(id));

        session.setAttribute(ATTR_CANCIONES, lista);

        return "redirect:/admin/canciones";
    }

    @SuppressWarnings("unchecked")
    private List<Cancion> getCanciones(HttpSession session) {
        List<Cancion> lista = (List<Cancion>) session.getAttribute(ATTR_CANCIONES);
        if (lista == null) {
            lista = new ArrayList<>();
            session.setAttribute(ATTR_CANCIONES, lista);
        }
        return lista;
    }

    private long nextId(HttpSession session) {
        AtomicLong seq = (AtomicLong) session.getAttribute(ATTR_COUNTER);
        if (seq == null) {
            seq = new AtomicLong(0);
            session.setAttribute(ATTR_COUNTER, seq);
        }
        return seq.incrementAndGet();
    }
}