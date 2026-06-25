package org.example.minispotify.controller;

import jakarta.servlet.http.HttpSession;
import org.example.minispotify.model.Cancion;
import org.example.minispotify.model.PlaylistItem;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    public static final String ATTR_CANCIONES_DISPONIBLES = "cancionesDisponibles";
    public static final String ATTR_PLAYLIST = "playlistUser";
    public static final String ATTR_HISTORIAL = "historialUser";

    @GetMapping("")
    public String dashboard(Model model, HttpSession session) {
        //asegurar las tres listas en sesion
        getCancionesDisponibles(session);
        getPlaylist(session);
        getHistorial(session);
        return "user/dashboard";
    }

    @GetMapping("/playlist")
    public String playlist(Model model, HttpSession session) {
        model.addAttribute("cancionesDisponibles", getCancionesDisponibles(session));
        model.addAttribute("playlist", getPlaylist(session));
        return "user/playlist";
    }

    @GetMapping("/playlist/agregar/{id}")
    public String agregar(@PathVariable Long id, HttpSession session) {
        List<Cancion> disponibles = getCancionesDisponibles(session);
        List<PlaylistItem> playlist = getPlaylist(session);
        List<PlaylistItem> historial = getHistorial(session);

        Cancion cancion = disponibles.stream()
                .filter(c -> c.getId() != null && c.getId().equals(id))
                .findFirst().orElse(null);

        if (cancion == null) {
            return "redirect:/user/playlist";
        }

        boolean yaEnPlaylist = playlist.stream()
                .anyMatch(p -> p.getEstado() == PlaylistItem.Estado.AGREGADO
                        && p.getCancion().getId().equals(id));

        if (yaEnPlaylist) {
            return "redirect:/user/playlist?error=duplicado";
        }

        PlaylistItem item = new PlaylistItem(cancion);
        playlist.add(item);

        historial.add(new PlaylistItem(cancion));

        session.setAttribute(ATTR_PLAYLIST, playlist);
        session.setAttribute(ATTR_HISTORIAL, historial);

        return "redirect:/user/playlist?ok=agregado";
    }

    @GetMapping("/playlist/eliminar/{id}")
    public String eliminarDePlaylist(@PathVariable Long id, HttpSession session) {
        List<PlaylistItem> playlist = getPlaylist(session);
        List<PlaylistItem> historial = getHistorial(session);

        Cancion cancion = playlist.stream()
                .filter(p -> p.getCancion().getId().equals(id))
                .map(PlaylistItem::getCancion).findFirst().orElse(null);

        // marcar como ELIMINADO en playlist
        playlist.stream()
                .filter(p -> p.getCancion().getId().equals(id)
                        && p.getEstado() == PlaylistItem.Estado.AGREGADO)
                .findFirst()
                .ifPresent(p -> p.setEstado(PlaylistItem.Estado.ELIMINADO));

        // registrar eliminacion en historial
        if (cancion != null) {
            historial.add(new PlaylistItem(cancion, java.time.LocalDateTime.now(), PlaylistItem.Estado.ELIMINADO));
        }

        session.setAttribute(ATTR_PLAYLIST, playlist);
        session.setAttribute(ATTR_HISTORIAL, historial);

        return "redirect:/user/playlist";
    }

    @GetMapping("/historial")
    public String historial(Model model, HttpSession session) {
        model.addAttribute("historial", getHistorial(session));
        return "user/historial";
    }

    @GetMapping("/historial/detalle/{index}")
    public String detalleHistorial(@PathVariable int index, Model model, HttpSession session) {
        List<PlaylistItem> historial = getHistorial(session);
        if (index < 0 || index >= historial.size()) {
            return "redirect:/user/historial";
        }
        model.addAttribute("item", historial.get(index));
        model.addAttribute("index", index);
        return "user/historialDetalle";
    }

    @SuppressWarnings("unchecked")
    private List<Cancion> getCancionesDisponibles(HttpSession session) {
        List<Cancion> lista = (List<Cancion>) session.getAttribute(ATTR_CANCIONES_DISPONIBLES);
        if (lista == null) {
            lista = new ArrayList<>(demoCanciones());
            session.setAttribute(ATTR_CANCIONES_DISPONIBLES, lista);
        }
        return lista;
    }

    @SuppressWarnings("unchecked")
    private List<PlaylistItem> getPlaylist(HttpSession session) {
        List<PlaylistItem> lista = (List<PlaylistItem>) session.getAttribute(ATTR_PLAYLIST);
        if (lista == null) {
            lista = new ArrayList<>();
            session.setAttribute(ATTR_PLAYLIST, lista);
        }
        return lista;
    }

    @SuppressWarnings("unchecked")
    private List<PlaylistItem> getHistorial(HttpSession session) {
        List<PlaylistItem> lista = (List<PlaylistItem>) session.getAttribute(ATTR_HISTORIAL);
        if (lista == null) {
            lista = new ArrayList<>();
            session.setAttribute(ATTR_HISTORIAL, lista);
        }
        return lista;
    }

    /** Canciones demo precargadas la primera vez que un USER entra a su sesion. */
    private List<Cancion> demoCanciones() {
        List<Cancion> demo = new ArrayList<>();
        demo.add(new Cancion(1L, "Bohemian Rhapsody",   "Queen",          "Rock",     "5:55"));
        demo.add(new Cancion(2L, "Billie Jean",        "Michael Jackson","Pop",      "4:54"));
        demo.add(new Cancion(3L, "Shape of You",       "Ed Sheeran",     "Pop",      "3:53"));
        demo.add(new Cancion(4L, "Smells Like Teen Spirit","Nirvana",    "Grunge",   "5:01"));
        demo.add(new Cancion(5L, "Hotel California",   "Eagles",         "Rock",     "6:30"));
        demo.add(new Cancion(6L, "Blinding Lights",    "The Weeknd",     "Synthpop", "3:20"));
        demo.add(new Cancion(7L, "Levitating",         "Dua Lipa",       "Pop",      "3:23"));
        demo.add(new Cancion(8L, "Watermelon Sugar",   "Harry Styles",   "Pop Rock", "2:54"));
        return demo;
    }
}