/* Offline, dependency-free field profile helper for the Czech Soil Map app. */
(function (global) {
  'use strict';
  const DATA = () => global.CSM_SOIL_PROFILE_DATA;
  const TEXT = {
    cs: {
      search: 'Hledat půdní jednotku', select: 'Mapová jednotka',
      choose: 'Vyberte jednotku', noMatch: 'Výběru odpovídá více či žádná jednotka. Zkuste jiný výraz.',
      noProfile: 'Pro tuto položku není připravena samostatná profilová šablona. Popis jednotky a WRB zůstává dostupný výše.',
      mapLabel: 'Název jednotky ČGS · TKSP', wrb: 'WRB 2022 podle ČGS',
      summary: 'Stručná charakteristika', setting: 'Typické prostředí', substrate: 'Častý substrát', water: 'Voda a odvodnění', wrbNote: 'Poznámka ČGS',
      profile: 'Schematický profil', depth: 'Hloubka', horizon: 'Horizont', colour: 'Orientační barva',
      cueTitle: 'Čeho si v terénu všímat', add: 'Přidat terénní vodítka do poznámky',
      cuesAdded: 'Vodítka byla připojena k poznámce.', cuesReady: 'V náhledu jsou vodítka připravena k vložení do terénní poznámky.',
      unitCount: n => `${n} půdních jednotek z dominantních, doprovodných a doplňkových položek ČGS.`, disclaimer: 'Schéma je obecná pomůcka pro půdní skupinu, nikoli profil konkrétního místa. Hloubky jsou orientační; barvy nejsou Munsellovy standardy. Rozhoduje pozorovaný profil.',
      checklistTitle: 'Záznam při odkryvu', checklist: [
        'Zapište hloubku a mocnost každého horizontu.',
        'Barvu hodnoťte na vlhkém vzorku; uveďte Munsellův kód, pokud jej používáte.',
        'Odhadněte zrnitost hmatem a zaznamenejte strukturu, konzistenci, póry a kořeny.',
        'Všímejte si skeletu, ostrých či pozvolných přechodů a změn substrátu.',
        'Zaznamenejte zamokření, rezavé skvrny, šedé redukční barvy a zápach.',
        'Připište reliéf, polohu ve svahu, využití plochy a počasí před odběrem.'
      ],
      empty: 'Pro tento mapový bod nejsou dostupná data ČGS. Vyberte jednotku ručně nebo doplňte terénní určení.'
    },
    en: {
      search: 'Search soil map units', select: 'Map unit',
      choose: 'Choose a unit', noMatch: 'No matching unit. Try a different search term.',
      noProfile: 'No separate profile template is available for this entry. The map-unit label and ČGS WRB data remain available above.',
      mapLabel: 'ČGS map-unit label · TKSP', wrb: 'WRB 2022 from ČGS',
      summary: 'Short description', setting: 'Typical setting', substrate: 'Common parent material', water: 'Water and drainage', wrbNote: 'ČGS note',
      profile: 'Schematic profile', depth: 'Depth', horizon: 'Horizon', colour: 'Indicative colour',
      cueTitle: 'What to look for in the field', add: 'Append field cues to note',
      cuesAdded: 'Field cues were appended to the note.', cuesReady: 'The preview has prepared these cues for a field note.',
      unitCount: n => `${n} soil units from ČGS dominant, codominant and additional map entries.`, disclaimer: 'This is a general aid for a soil group, not a profile at the selected location. Depths are indicative; colours are not Munsell standards. Record the observed profile.',
      checklistTitle: 'Record at the exposure', checklist: [
        'Record the depth and thickness of each horizon.',
        'Assess colour on a moist sample; add a Munsell notation if used.',
        'Estimate texture by feel and describe structure, consistency, pores and roots.',
        'Note coarse fragments, boundary shape and changes in parent material.',
        'Record waterlogging, rusty mottles, grey reduced colours and odour.',
        'Add landform, slope position, land use and recent weather.'
      ],
      empty: 'ČGS map data are unavailable at this point. Choose a unit manually or record your field identification.'
    }
  };

  function el(tag, cls, text) {
    const n = document.createElement(tag);
    if (cls) n.className = cls;
    if (text !== undefined) n.textContent = text;
    return n;
  }

  function mount(container, attributes, options) {
    const data = DATA();
    if (!container || !data) return null;
    const opts = options || {};
    const lang = opts.lang === 'en' ? 'en' : 'cs';
    const t = TEXT[lang];
    const units = (data.map_units || []).filter(u => u.is_soil);
    const profiles = new Map((data.profiles || []).map(p => [p.id, p]));
    const incoming = attributes || {};
    let selectedId = null;
    const root = el('section', 'csm-pf');
    root.lang = lang;
    root.setAttribute('aria-label', lang === 'cs' ? 'Orientační půdní profil' : 'Indicative soil profile');
    const controls = el('div', 'csm-pf-controls');
    const searchLabel = el('label', 'csm-pf-label', t.search);
    const search = el('input', 'csm-pf-search');
    search.type = 'search'; search.autocomplete = 'off'; searchLabel.appendChild(search);
    const selectLabel = el('label', 'csm-pf-label', t.select);
    const select = el('select', 'csm-pf-select'); selectLabel.appendChild(select);
    controls.appendChild(searchLabel); controls.appendChild(selectLabel);
    const count = el('p', 'csm-pf-count', t.unitCount(data.soil_unit_count || units.length));
    const status = el('p', 'csm-pf-status'); status.setAttribute('aria-live', 'polite');
    const body = el('div', 'csm-pf-body');
    const foot = el('p', 'csm-pf-disclaimer', t.disclaimer);
    root.appendChild(controls); root.appendChild(count); root.appendChild(status); root.appendChild(body); root.appendChild(foot);
    container.innerHTML = ''; container.appendChild(root);

    function unitLabel(u) { return lang === 'cs' ? u.name_cs : u.name_en; }
    function refreshOptions() {
      const q = search.value.trim().toLocaleLowerCase(lang === 'cs' ? 'cs-CZ' : 'en-US');
      const found = units.filter(u => !q || [u.name_cs, u.name_en, u.wrb2022_code, u.wrb2022_name].join(' ').toLocaleLowerCase().includes(q));
      select.innerHTML = '';
      const placeholder = el('option', '', t.choose); placeholder.value = ''; select.appendChild(placeholder);
      for (const u of found) {
        const op = el('option', '', unitLabel(u) + (lang === 'cs' ? ' · ' + u.name_en : ' · ' + u.name_cs));
        op.value = u.id; select.appendChild(op);
      }
      if (!found.length) { selectedId = null; select.value = ''; render(); return; }
      if (selectedId && !found.some(u => u.id === selectedId)) selectedId = found[0].id;
      select.value = selectedId || '';
      render();
    }
    function render() {
      body.innerHTML = '';
      const unit = units.find(u => u.id === selectedId);
      if (!unit) { status.textContent = search.value ? t.noMatch : t.empty; return; }
      status.textContent = '';
      const heading = el('div', 'csm-pf-map-heading');
      heading.appendChild(el('span', 'csm-pf-kicker', t.mapLabel));
      heading.appendChild(el('strong', 'csm-pf-map-name', unit.name_cs));
      if (unit.wrb2022_code || unit.wrb2022_name || unit.wrb2022_note) {
        const wrb = el('div', 'csm-pf-wrb');
        if (unit.wrb2022_code || unit.wrb2022_name) {
          wrb.appendChild(el('span', 'csm-pf-kicker', t.wrb));
          wrb.appendChild(el('span', 'csm-pf-wrb-value', [unit.wrb2022_code, unit.wrb2022_name].filter(Boolean).join(' · ')));
        }
        if (unit.wrb2022_note) wrb.appendChild(el('small', 'csm-pf-wrb-note', t.wrbNote + ': ' + unit.wrb2022_note));
        heading.appendChild(wrb);
      }
      heading.appendChild(el('span', 'csm-pf-map-gloss', unit.name_en));
      body.appendChild(heading);
      const profile = profiles.get(unit.profile_id);
      if (!profile) { body.appendChild(el('p', 'csm-pf-empty', t.noProfile)); return; }
      const card = el('div', 'csm-pf-overview');
      const fields = [
        [t.summary, profile['summary_' + lang]], [t.setting, profile['landscape_' + lang]],
        [t.substrate, profile['substrate_' + lang]], [t.water, profile['water_' + lang]]
      ];
      for (const [label, value] of fields) {
        const d = el('div', 'csm-pf-info');
        d.appendChild(el('b', '', label));
        d.appendChild(el('span', '', value || ''));
        card.appendChild(d);
      }
      body.appendChild(card);
      const profileTitle = el('h3', 'csm-pf-title', t.profile + ' · ' + profile['title_' + lang]); body.appendChild(profileTitle);
      const diagram = el('div', 'csm-pf-diagram');
      const ruler = el('div', 'csm-pf-ruler');
      const maxDepth = Math.max(100, ...profile.horizons.map(h => h.to_cm));
      const marks = [...new Set([0, ...profile.horizons.map(h => h.to_cm)])].sort((a, b) => a - b);
      for (const m of marks) { const mark = el('span', '', m + ' cm'); mark.style.top = (m / maxDepth * 100) + '%'; ruler.appendChild(mark); }
      const layers = el('div', 'csm-pf-layers');
      const detail = el('div', 'csm-pf-detail');
      for (const h of profile.horizons) {
        const layer = el('button', 'csm-pf-layer'); layer.type = 'button';
        layer.style.backgroundColor = h.color;
        layer.style.minHeight = Math.max(34, (h.to_cm - h.from_cm) / maxDepth * 255) + 'px';
        layer.setAttribute('aria-label', `${h.symbol}, ${h.from_cm}–${h.to_cm} cm`);
        const sym = el('strong', '', h.symbol); const interval = el('span', '', `${h.from_cm}–${h.to_cm} cm`);
        layer.appendChild(sym); layer.appendChild(interval);
        layer.addEventListener('click', () => {
          detail.innerHTML = '';
          detail.appendChild(el('b', '', t.horizon + ' ' + h.symbol));
          detail.appendChild(el('span', '', `${t.depth}: ${h.from_cm}–${h.to_cm} cm`));
          detail.appendChild(el('span', '', `${t.colour}: ${h['colour_' + lang]}`));
          detail.appendChild(el('span', '', h['note_' + lang]));
          layers.querySelectorAll('.csm-pf-layer').forEach(x => x.classList.remove('is-active')); layer.classList.add('is-active');
        });
        layers.appendChild(layer);
      }
      diagram.appendChild(ruler); diagram.appendChild(layers); body.appendChild(diagram);
      const first = profile.horizons[0];
      if (first) {
        detail.appendChild(el('b', '', t.horizon + ' ' + first.symbol));
        detail.appendChild(el('span', '', `${t.depth}: ${first.from_cm}–${first.to_cm} cm`));
        detail.appendChild(el('span', '', `${t.colour}: ${first['colour_' + lang]}`));
        detail.appendChild(el('span', '', first['note_' + lang]));
      }
      body.appendChild(detail);
      const cues = el('section', 'csm-pf-cues'); cues.appendChild(el('h3', 'csm-pf-title', t.cueTitle));
      const cueList = el('ul');
      for (const cue of profile.cues || []) cueList.appendChild(el('li', '', cue[lang]));
      cues.appendChild(cueList);
      const add = el('button', 'csm-pf-add', t.add); add.type = 'button';
      add.addEventListener('click', () => {
        if (typeof opts.onCuesSelected === 'function') {
          const lines = (profile.cues || []).map(c => '• ' + c[lang]);
          opts.onCuesSelected(`${profile['title_' + lang]} — ${t.cueTitle}:\n${lines.join('\n')}`);
        }
        status.textContent = typeof opts.onCuesSelected === 'function' ? t.cuesAdded : t.cuesReady;
      });
      cues.appendChild(add); body.appendChild(cues);
      const checklist = el('details', 'csm-pf-checklist'); checklist.appendChild(el('summary', '', t.checklistTitle));
      const list = el('ul'); for (const item of t.checklist) list.appendChild(el('li', '', item)); checklist.appendChild(list); body.appendChild(checklist);
    }
    search.addEventListener('input', refreshOptions);
    select.addEventListener('change', () => { selectedId = select.value || null; render(); });
    const targetPid = incoming.profile_id;
    if (targetPid) {
      const matchByPid = units.find(u => u.profile_id === targetPid || u.id === targetPid);
      if (matchByPid) selectedId = matchByPid.id;
    }
    const exact = incoming.p1_jednot || incoming.p1_wrb22_soilname || incoming.name_cs || incoming.name_en;
    if (!selectedId && exact) {
      const q = String(exact).trim().toLocaleLowerCase();
      let match = units.find(u =>
        (u.id && u.id.toLocaleLowerCase() === q) ||
        (u.profile_id && u.profile_id.toLocaleLowerCase() === q) ||
        (u.name_cs && u.name_cs.toLocaleLowerCase() === q) ||
        (u.name_en && u.name_en.toLocaleLowerCase() === q) ||
        (u.wrb2022_name && u.wrb2022_name.toLocaleLowerCase() === q) ||
        (u.wrb2022_code && u.wrb2022_code.toLocaleLowerCase() === q)
      );
      if (!match) {
        match = units.find(u =>
          (u.name_cs && (q.includes(u.name_cs.toLocaleLowerCase()) || u.name_cs.toLocaleLowerCase().includes(q))) ||
          (u.name_en && (q.includes(u.name_en.toLocaleLowerCase()) || u.name_en.toLocaleLowerCase().includes(q))) ||
          (u.wrb2022_name && (q.includes(u.wrb2022_name.toLocaleLowerCase()) || u.wrb2022_name.toLocaleLowerCase().includes(q)))
        );
      }
      if (!match) {
        const mainTerm = q.split(/[\s,(]+/)[0];
        if (mainTerm && mainTerm.length >= 3) {
          match = units.find(u =>
            (u.name_cs && u.name_cs.toLocaleLowerCase().startsWith(mainTerm)) ||
            (u.name_en && u.name_en.toLocaleLowerCase().startsWith(mainTerm)) ||
            (u.wrb2022_name && u.wrb2022_name.toLocaleLowerCase().startsWith(mainTerm))
          );
        }
      }
      if (match) selectedId = match.id;
    }
    refreshOptions();
    if (!exact) status.textContent = t.empty;
    return { root, refresh: refreshOptions };
  }

  global.CSMSoilProfile = { mount };
})(window);
