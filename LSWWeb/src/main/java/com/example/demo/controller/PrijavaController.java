package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.KategorijaService;
import com.example.demo.service.KorisnikService;
import com.example.demo.service.PrijavaService;
import com.example.demo.service.TakmicenjeService;

import jakarta.servlet.http.HttpSession;
import model.Kategorija;
import model.Korisnik;
import model.Prijava;
import model.Takmicenje;

@Controller
@RequestMapping("/prijava/")
public class PrijavaController {
	@Autowired
	PrijavaService ps;

	@Autowired
	TakmicenjeService ts;

	@Autowired
	KategorijaService katS;

	@Autowired
	KorisnikService korS;

	@GetMapping("prijavi_se/{tId}")
	public String prijaviSe(@PathVariable("tId") int tId, Model model, HttpSession session,
			RedirectAttributes redirectAttr) {
		Korisnik k = (Korisnik) session.getAttribute("ulogovan");
		Takmicenje t = ts.getTakmicenje(tId);

		Kategorija kat = katS.nadjiKategorijuZaKorisnika(k, korS.godine(k.getId()));

		Prijava p = ps.prijaviSe(k, t);
		if (p == null) {
			redirectAttr.addFlashAttribute("error", "Već ste prijavljeni na ovo takmičenje!");
			return "redirect:/takmicenje/prijava/{tId}";
		}

		redirectAttr.addFlashAttribute("success", "Uspešno ste se prijavili u kategoriji " + kat.getNaziv());
		return "redirect:/takmicenje/prijava/{tId}";
	}

	@GetMapping("odjavi_se/{tId}")
	public String odjaviSe(@PathVariable("tId") int tId, Model model, HttpSession session,
			RedirectAttributes redirectAttr) {
		Korisnik k = (Korisnik) session.getAttribute("ulogovan");
		Takmicenje t = ts.getTakmicenje(tId);

		if (k == null) {
			redirectAttr.addFlashAttribute("error", "Niste ulogovani!");
			return "redirect:/takmicenje/prijava/{tId}";
		}
		if (t == null) {
			redirectAttr.addFlashAttribute("error", "Takmicenje ne postoji!");
			return "redirect:/takmicenje/prijava/{tId}";
		}

		if (!ps.odjaviSe(k, t)) {
			redirectAttr.addFlashAttribute("error", "Niste ni bili prijavljeni na ovo takmičenje.");
			return "redirect:/takmicenje/prijava/{tId}";
		}

		redirectAttr.addFlashAttribute("success", "Uspešno ste se odjavili sa takmičenja.");
		return "redirect:/takmicenje/prijava/{tId}";
	}
}
