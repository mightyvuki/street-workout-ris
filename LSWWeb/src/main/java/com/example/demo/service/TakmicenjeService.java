package com.example.demo.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.repository.TakmicenjeRepository;

import model.Korisnik;
import model.Prijava;
import model.Takmicenje;

@Service
public class TakmicenjeService {
	@Autowired
	TakmicenjeRepository tr;
	
	@Autowired
	PrijavaService ps;
	
	@Autowired
	KorisnikService ks;
	
	public List<Takmicenje> getOdrzanaTakmicenja() {
		return tr.findByDatumBefore(new Date());
	}
	
	public List<Takmicenje> getNajavljenaTakmicenja() {
		return tr.findByDatumAfter(new Date());
	}
	
	public List<Takmicenje> getNajavljenaTakmicenjaZaKorisnika(int id) {
		return tr.findFutureTakmicenjaByKorisnikId(id, new Date());
	}
	
	public Takmicenje getTakmicenje(int id) {
		return tr.findById(id).orElse(null);
	}

	public List<Takmicenje> findAll() {
		return tr.findAll();
	}
	
	public Takmicenje save(Takmicenje t) {
		return tr.save(t);
	}

	@Transactional
	public void delete(Takmicenje takmicenje) {
		tr.delete(takmicenje);
	}
	
	public Map<Takmicenje, List<Korisnik>> getTakmicariPoTakmicenjima() {
        List<Takmicenje> takmicenja = tr.findAll();
        Map<Takmicenje, List<Korisnik>> mapa = new HashMap<>();
        for (Takmicenje t : takmicenja) {
        	List<Prijava> prijave = ps.findByTakmicenje(t);
        	List<Korisnik> takmicari = new ArrayList<Korisnik>();
        	for (Prijava p : prijave) {
        		 takmicari.add(p.getKorisnik());
        	}
            mapa.put(t, takmicari);
        }
        return mapa;
    }
}
