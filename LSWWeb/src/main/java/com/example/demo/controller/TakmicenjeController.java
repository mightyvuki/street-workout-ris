package com.example.demo.controller;

import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.service.KategorijaService;
import com.example.demo.service.PrijavaService;
import com.example.demo.service.RezultatService;
import com.example.demo.service.TakmicenjeService;

import model.Kategorija;
import model.Prijava;
import model.Rezultat;
import model.Takmicenje;

@Controller
@RequestMapping("/takmicenje/")
public class TakmicenjeController {
	
	@Autowired
	TakmicenjeService ts;
	
	@Autowired
	PrijavaService ps;
	
	@Autowired
	KategorijaService ks;
	
	@Autowired
	RezultatService rs;
	
	@GetMapping("prijava/{id}")
	public String prikaziNajavljeno(@PathVariable("id") int id, Model model) {
		Takmicenje t = ts.getTakmicenje(id);
		
		List<Prijava> p = ps.nadjiZaTakmicenje(id);
		model.addAttribute("takmicenje", t);
		model.addAttribute("prijave", p);
		model.addAttribute("odrzano", false);
		
		return "takmicenje/detaljnije";
	}
	
	@GetMapping("rezultati/{id}")
	public String prikaziOdrzano(@PathVariable("id") int id, Model model) {
		Takmicenje t = ts.getTakmicenje(id);
		List<Kategorija> kategorije = ks.sveKategorije();
		HashMap<Kategorija, List<Rezultat>> rezultati = new HashMap<>();
		for (Kategorija k : kategorije) {
			List<Rezultat> r = rs.getRezultatiKategorije(id, k.getId());
			rezultati.put(k, r);
		}
		model.addAttribute("takmicenje", t);
		model.addAttribute("rezultati", rezultati);
		model.addAttribute("odrzano", true);
		return "takmicenje/detaljnije";
	}
}
