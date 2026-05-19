package com.example.demo.controller;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.KorisnikDTO;
import com.example.demo.security.CustomUserDetail;
import com.example.demo.service.KorisnikService;
import com.example.demo.service.TakmicenjeService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import model.Korisnik;

@Controller
@RequestMapping("/accController/")
public class AccountController {
	@Autowired
	HomeController homeController;

	@Autowired
	KorisnikService ks;

	@Autowired
	TakmicenjeService ts;

	@GetMapping("login")
	public String loginPage() {
		return "login/login";
	}

	@GetMapping("preusmeriNakonLogin")
	public String getPocetnaUlogovan(HttpServletRequest request) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		Korisnik k = ((CustomUserDetail) authentication.getPrincipal()).getK(); // vraca detalje o korisniku
		request.getSession().setAttribute("ulogovan", k);

		if (k.getUloga().getNaziv().equals("ADMIN")) {
			return "redirect:/adminController/home";
		} else if (k.getUloga().getNaziv().equals("USER")) {
			return "redirect:/";
		} else {
			return "login/login";
		}
	}

	@GetMapping("register")
	public String registerPage(Model model) {
		model.addAttribute("korisnik", new KorisnikDTO());
		return "login/register";
	}

	@PostMapping("register")
	public String registerUser(@Valid @ModelAttribute("korisnik") KorisnikDTO k, BindingResult bindingResult,
			Model model, RedirectAttributes redirectAttributes) {

		BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
		k.setPassword(passwordEncoder.encode(k.getPassword()));

		if (bindingResult.hasErrors()) {
			return "login/register";
		}

		if (ks.postojiUsername(k.getUsername())) {
			model.addAttribute("error", "Korisnicko ime vec postoji!");
			return "login/register";
		}
		if (ks.postojiEmail(k.getEmail())) {
			model.addAttribute("error", "Email ime vec postoji!");
			return "login/register";
		}

		ks.register(k);

		redirectAttributes.addFlashAttribute("success", "Uspešno ste se registrovali! Sada se možete prijaviti.");
		return "redirect:/accController/login";
	}

	@InitBinder
	public void initBinder(WebDataBinder binder) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		sdf.setLenient(true);
		binder.registerCustomEditor(Date.class, new CustomDateEditor(sdf, true));
	}

	@GetMapping("logout")
	public String logout(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		return "redirect:/";
	}
}
