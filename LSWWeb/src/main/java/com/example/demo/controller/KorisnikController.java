package com.example.demo.controller;

import java.util.Date;
import java.util.List;
import java.text.SimpleDateFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.repository.UlogaRepository;
import com.example.demo.service.DisciplinaService;
import com.example.demo.service.KorisnikService;
import com.example.demo.service.RezultatService;
import com.example.demo.service.TakmicenjeService;

import jakarta.servlet.http.HttpSession;
import model.Korisnik;
import model.Rezultat;

@Controller
@RequestMapping("/userController/")
public class KorisnikController {
	@Autowired
	KorisnikService ks;
	
	@Autowired
	RezultatService rs;
	
	@Autowired
	DisciplinaService ds;
	
	@Autowired
	TakmicenjeService ts;

	@GetMapping("editProfile")
	public String editProfilePage(Model model, HttpSession session) {
		Korisnik ulogovan = (Korisnik) session.getAttribute("ulogovan");
        model.addAttribute("korisnik", ulogovan);
		return "user/editProfile";
	}
	
	@InitBinder
	public void initBinder(WebDataBinder binder) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		sdf.setLenient(true);
		binder.registerCustomEditor(Date.class, new CustomDateEditor(sdf, true));
	}
	
	@GetMapping("results")
	public String getResults(Model model, HttpSession session) {
	    Korisnik ulogovan = (Korisnik) session.getAttribute("ulogovan");
	    if (ulogovan == null) 
	    	return "redirect:/accController/login";

	    model.addAttribute("rezultati", rs.getRezultatiKorisnika(ulogovan.getId()));
	    model.addAttribute("korisnik", ulogovan);
	    model.addAttribute("discipline", ds.sveDiscipline());

	    return "user/results";
	}
	
	@GetMapping("upcoming")
	public String getUpcoming(Model model, HttpSession session) {
		Korisnik ulogovan = (Korisnik) session.getAttribute("ulogovan");
	    if (ulogovan == null) 
	    	return "redirect:/accController/login";
	    
	    model.addAttribute("korisnik", ulogovan);
		model.addAttribute("sledeca", ts.getNajavljenaTakmicenjaZaKorisnika(ulogovan.getId()));
	    
	    return "user/upcoming";
	}
	
	@PostMapping("updateProfile")
	public String updateUser(
			@ModelAttribute("korisnik") Korisnik k,
            HttpSession session,
            RedirectAttributes redirectAttrs) {
		
		Korisnik ulogovan = (Korisnik) session.getAttribute("ulogovan");

        if (!k.getUsername().equals(ulogovan.getUsername()) && ks.postojiUsername(k.getUsername())) {
            redirectAttrs.addFlashAttribute("error", "Korisničko ime već postoji!");
            return "redirect:/userController/editProfile";
        }

        if (!k.getEmail().equals(ulogovan.getEmail()) && ks.postojiEmail(k.getEmail())) {
            redirectAttrs.addFlashAttribute("error", "Email već postoji!");
            return "redirect:/userController/editProfile";
        }
		
        Korisnik azuriran = ks.update(k);
        session.setAttribute("ulogovan", azuriran);

        redirectAttrs.addFlashAttribute("success", "Uspešno ste izmenili profil!");
        return "redirect:/userController/editProfile";
	}
	
}
