package com.example.demo.controller;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.data.repository.query.Param;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.TakmicenjeDTO;
import com.example.demo.service.AdminService;
import com.example.demo.service.DisciplinaService;
import com.example.demo.service.KorisnikService;
import com.example.demo.service.PrijavaService;
import com.example.demo.service.TakmicenjeService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Disciplina;
import model.Korisnik;
import model.Prijava;
import model.Takmicenje;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Controller
@RequestMapping("/adminController")
public class AdminController {

	@Autowired
	private PrijavaService ps;

	@Autowired
	private TakmicenjeService ts;
	
	@Autowired
	private KorisnikService ks;
	
	@Autowired
	private AdminService as;
	
	@Autowired
	private DisciplinaService ds;

	@GetMapping("/home")
	public String dashboard(HttpSession session) {
		Korisnik ulogovan = (Korisnik) session.getAttribute("ulogovan");
		if (ulogovan != null && ulogovan.getUloga().getNaziv().equalsIgnoreCase("admin"))
			return "admin/adminHome";
		return "redirect:/";
	}

	@GetMapping("/takmicenja")
	public String prikaziTakmicenja(Model model) {
		model.addAttribute("takmicenja", ts.findAll());
		return "admin/takmicenja";
	}

	@GetMapping("/takmicenja/novo")
	public String formaDodajTakmicenje(Model model) {
		model.addAttribute("takmicenje", new Takmicenje());
		return "admin/dodajTakmicenje";
	}

	@GetMapping("/takmicenja/izmeni/{id}")
	public String formaIzmeniTakmicenje(@PathVariable("id") int id, Model model, RedirectAttributes redirectAttr) {
	    Takmicenje takmicenje = ts.getTakmicenje(id);
	    if (takmicenje == null) {
	        redirectAttr.addFlashAttribute("error", "Takmičenje nije pronađeno.");
	        return "redirect:/adminController/takmicenja";
	    }
	    model.addAttribute("takmicenje", takmicenje);
	    return "admin/dodajTakmicenje";
	}

	@InitBinder
	public void initBinder(WebDataBinder binder) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		sdf.setLenient(true);
		binder.registerCustomEditor(Date.class, new CustomDateEditor(sdf, true));
	}

	@PostMapping("/takmicenja/sacuvaj")
	public String sacuvajTakmicenje(@ModelAttribute("takmicenje") Takmicenje takmicenje, HttpSession session, Model model, RedirectAttributes redirectAttr) {
		try {
			Korisnik ulogovan = (Korisnik) session.getAttribute("ulogovan");
			if (ulogovan == null || !ulogovan.getUloga().getNaziv().equalsIgnoreCase("admin")) {
				return "redirect:/";
			}

			takmicenje.setOrganizator(ulogovan); // zato sto je organizator onaj koji je napravio

			ts.save(takmicenje);
			redirectAttr.addFlashAttribute("success", "Takmičenje je uspešno dodato!");

			return "redirect:/adminController/takmicenja";

		} catch (Exception e) {
			e.printStackTrace();
			model.addAttribute("error", "Došlo je do greške prilikom dodavanja takmičenja.");
			return "admin/dodajTakmicenje";
		}
	}

	@PostMapping("/takmicenja/izmeni")
	public String izmeniTakmicenje(@ModelAttribute("takmicenje") Takmicenje takmicenje, HttpSession session, RedirectAttributes redirectAttr) {
	    Korisnik ulogovan = (Korisnik) session.getAttribute("ulogovan");
	    if (ulogovan == null || !ulogovan.getUloga().getNaziv().equalsIgnoreCase("admin")) {
	        return "redirect:/";
	    }

	    Takmicenje postojeci = ts.getTakmicenje(takmicenje.getId());
	    if (postojeci == null) {
	        redirectAttr.addFlashAttribute("error", "Takmičenje nije pronađeno.");
	        return "redirect:/adminController/takmicenja";
	    }

	    postojeci.setNaziv(takmicenje.getNaziv());
	    postojeci.setDatum(takmicenje.getDatum());
	    postojeci.setLokacija(takmicenje.getLokacija());
	    postojeci.setOpis(takmicenje.getOpis());

	    ts.save(postojeci);
	    redirectAttr.addFlashAttribute("success", "Takmičenje je uspešno izmenjeno!");
	    return "redirect:/adminController/takmicenja";
	}
	
	@GetMapping("/takmicenja/obrisi/{id}")
	public String obrisiTakmicenje(@PathVariable("id") int id, HttpSession session, RedirectAttributes redirectAttr) {
	    Korisnik ulogovan = (Korisnik) session.getAttribute("ulogovan");
	    if (ulogovan == null || !ulogovan.getUloga().getNaziv().equalsIgnoreCase("admin")) {
	        redirectAttr.addFlashAttribute("error", "Nemate dozvolu za ovu akciju.");
	        return "redirect:/";
	    }

	    Takmicenje takmicenje = ts.getTakmicenje(id);
	    if (takmicenje == null) {
	        redirectAttr.addFlashAttribute("error", "Takmičenje nije pronađeno.");
	        return "redirect:/adminController/takmicenja";
	    }

	    try {
	        ts.delete(takmicenje);
	        redirectAttr.addFlashAttribute("success", "Takmičenje je uspešno obrisano!");
	    } catch (Exception e) {
	        e.printStackTrace();
	        redirectAttr.addFlashAttribute("error", "Došlo je do greške prilikom brisanja takmičenja.");
	    }

	    return "redirect:/adminController/takmicenja";
	}
	
	@GetMapping("/prijave")
	public String prikaziPrijave(@Param("takmicenjeId") Integer takmicenjeId, Model model) {
	    List<Takmicenje> takmicenja = ts.findAll();
	    model.addAttribute("takmicenja", takmicenja);
	    List<Korisnik> korisnici = ks.findAllByUloga("user");
	    model.addAttribute("korisnici", korisnici);

	    List<Prijava> prijave;
	    if (takmicenjeId != null) {
	        Takmicenje t = ts.getTakmicenje(takmicenjeId);
	        prijave = ps.findByTakmicenje(t);
	        model.addAttribute("izabranoTakmicenje", t);
	    } else {
	        prijave = ps.findAll();
	    }
	    model.addAttribute("danas", new Date()); // ne moze se prijaviti na vec odrzane
	    model.addAttribute("prijave", prijave);
	    model.addAttribute("novaPrijava", new Prijava());
	    return "admin/prijave";
	}

	@PostMapping("/prijave/sacuvaj")
	public String sacuvajPrijavu(@RequestParam("korisnikId") int korisnikId, @RequestParam("takmicenjeId") int takmicenjeId, RedirectAttributes redirectAttr) {
	    try {
	        Prijava nova = new Prijava();
	        nova.setDatumPrijave(new Date());

	        Korisnik k = ks.getKorisnik(korisnikId);
	        Takmicenje t = ts.getTakmicenje(takmicenjeId);

	        nova.setKorisnik(k);
	        nova.setTakmicenje(t);

	        ps.save(nova);
	        redirectAttr.addFlashAttribute("success", "Prijava je uspešno dodata!");
	    } catch (Exception e) {
	        e.printStackTrace();
	        redirectAttr.addFlashAttribute("error", "Takmičar je već prijavljen.");
	    }
	    return "redirect:/adminController/prijave?takmicenjeId=" + takmicenjeId;
	}


	@GetMapping("/prijave/obrisi/{id}")
	public String obrisiPrijavu(@PathVariable("id") int id, RedirectAttributes redirectAttr) {
	    Prijava p = ps.getPrijava(id);
	    if (p == null) {
	        redirectAttr.addFlashAttribute("error", "Prijava nije pronađena.");
	        return "redirect:/adminController/prijave";
	    }
	    try {
	        ps.delete(p);
	        redirectAttr.addFlashAttribute("success", "Prijava je uspešno obrisana!");
	    } catch (Exception e) {
	        e.printStackTrace();
	        redirectAttr.addFlashAttribute("error", "Došlo je do greške prilikom brisanja prijave.");
	    }
	    return "redirect:/adminController/prijave?takmicenjeId=" + p.getTakmicenje().getId();
	}
	
	@GetMapping("/izvestaji/prijavljeniTakmicari.pdf")
	public void stampajBrojPrijavljenih(@RequestParam("takmicenjeId") int id, HttpServletResponse response, HttpSession session) {
		try {
			Takmicenje t = ts.getTakmicenje(id);
			
			JasperPrint jasperReport = as.kreirajIzvestajPrijavljenih(t);
			response.setContentType("text/html");
			response.setContentType("application/x-download");
			response.addHeader("Content-disposition", "attachment; filename=prijavljeniTakmicari.pdf");
			OutputStream out = response.getOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperReport, out);
			out.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@GetMapping("/izvestaji/prosekPoDisciplinama.pdf")
	public void stampajProsekDisciplina(@RequestParam("takmicenjeId") int id, HttpServletResponse response, HttpSession session) {
		try {
			Takmicenje t = ts.getTakmicenje(id);
			
			JasperPrint jasperReport = as.kreirajIzvestajProsekPoDisciplinama(t);
			response.setContentType("text/html");
			response.setContentType("application/x-download");
			response.addHeader("Content-disposition", "attachment; filename=prosekPoDisciplinama.pdf");
			OutputStream out = response.getOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperReport, out);
			out.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@GetMapping("/izvestaji/listaTakmicara")
	public String listaTakmicara(Model model) {
		List<Takmicenje> takmicenja = ts.findAll();
		model.addAttribute("takmicenja", takmicenja);
		return "izvestaji/listaTakmicara";
	}
	
	@GetMapping("/izvestaji/prosek")
	public String prosekPoDisciplinama(Model model) {
		List<Takmicenje> takmicenja = ts.findAll();
		model.addAttribute("takmicenja", takmicenja);
		return "izvestaji/prosekDisciplina";
	}

}
