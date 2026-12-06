const body = document.body;
const vetitesId = parseInt(body.getAttribute('data-vetites-id')) || 1;
const alapAr = parseInt(body.getAttribute('data-alapar')) || 3000;

const kedvezmenySzazalekok = {
    diak: parseInt(body.getAttribute('data-diak-szazalek')) || 20,
    nyugdijas: parseInt(body.getAttribute('data-nyugdijas-szazalek')) || 30,
    gyerek: parseInt(body.getAttribute('data-gyerek-szazalek')) || 50
};

let kivalasztottHelyek = [];

let kedvezmenyek = {
    diak: 0,
    nyugdijas: 0,
    gyerek: 0
};

document.addEventListener("DOMContentLoaded", function() {
    const mentettHelyek = sessionStorage.getItem('pendingHelyek');
    const mentettKedvezmenyek = sessionStorage.getItem('pendingKedvezmenyek');

    if (mentettHelyek) {
        kivalasztottHelyek = JSON.parse(mentettHelyek);
        sessionStorage.removeItem('pendingHelyek');
    }

    if (mentettKedvezmenyek) {
        kedvezmenyek = JSON.parse(mentettKedvezmenyek);
        sessionStorage.removeItem('pendingKedvezmenyek');
    }

    const szekElemek = document.querySelectorAll('.szek');
    szekElemek.forEach(element => {
        const sor = parseInt(element.getAttribute('data-sor'));
        const oszlop = parseInt(element.getAttribute('data-oszlop'));

        const isFoglalt = foglaltHelyek.some(h => h.sor === sor && h.oszlop === oszlop);

        if (isFoglalt) {
            element.classList.add('foglalt');
            element.style.backgroundColor = getComputedStyle(document.documentElement).getPropertyValue('--color-error-light').trim();
            element.style.cursor = 'not-allowed';
            element.removeAttribute('onclick');
        } else {
            const isKivalasztott = kivalasztottHelyek.some(h => h.sor === sor && h.oszlop === oszlop);
            if (isKivalasztott) {
                element.classList.add('selected');
                element.style.backgroundColor = getComputedStyle(document.documentElement).getPropertyValue('--color-ok').trim();
            }
        }
    });
    frissitUI();
});

function showLoading(uzenet) {
    const overlay = document.getElementById('loadingOverlay');
    const textEl = document.getElementById('loadingText');
    if (textEl && uzenet) textEl.textContent = uzenet;
    if (overlay) overlay.style.display = 'flex';
}

function szekKattintas(element) {
    if (element.classList.contains('foglalt')) {
        return;
    }

    const sor = parseInt(element.getAttribute('data-sor'));
    const oszlop = parseInt(element.getAttribute('data-oszlop'));
    const hibaDiv = document.getElementById('hibaUzenetszek');

    const index = kivalasztottHelyek.findIndex(h => h.sor === sor && h.oszlop === oszlop);

    if (index > -1) {
        kivalasztottHelyek.splice(index, 1);
        element.classList.remove('selected');
        element.style.backgroundColor = '';

        ellenorizKedvezmenyLimit();
        if(hibaDiv) hibaDiv.textContent = '';
    } else {
        const osszesSzekDb = document.querySelectorAll('.szek:not(.foglalt)').length;
        const maxMegengedett = Math.ceil(document.querySelectorAll('.szek').length * 0.10);

        if (kivalasztottHelyek.length >= maxMegengedett) {
            if(hibaDiv) {
                hibaDiv.textContent = `Legfeljebb ${maxMegengedett} db jegyet választhatsz ki egyszerre!`;
                hibaDiv.scrollIntoView({ behavior: 'smooth', block: 'center' });
            }
            return;
        }

        if(hibaDiv) hibaDiv.textContent = '';
        kivalasztottHelyek.push({ sor: sor, oszlop: oszlop });
        element.classList.add('selected');
        element.style.backgroundColor = getComputedStyle(document.documentElement).getPropertyValue('--color-ok').trim();
    }

    frissitUI();
}

function kedvezmenyModosit(tipus, irany) {
    const hibaDiv = document.getElementById('hibaUzenetked');
    const osszesJegy = kivalasztottHelyek.length;
    const osszesKedvezmeny = kedvezmenyek.diak + kedvezmenyek.nyugdijas + kedvezmenyek.gyerek;

    if (irany === 1) {
        if (osszesKedvezmeny >= osszesJegy) {
            if(hibaDiv) {
                hibaDiv.textContent = "A kedvezmények összege nem haladhatja meg a kiválasztott jegyek darabszámát!";
                hibaDiv.scrollIntoView({ behavior: 'smooth', block: 'center' });
            }
            return;
        }
        kedvezmenyek[tipus]++;
    } else if (irany === -1) {
        if (kedvezmenyek[tipus] > 0) {
            kedvezmenyek[tipus]--;
            if(hibaDiv) hibaDiv.textContent = "";
        }
    }

    frissitUI();
}

function ellenorizKedvezmenyLimit() {
    let osszesKedvezmeny = kedvezmenyek.diak + kedvezmenyek.nyugdijas + kedvezmenyek.gyerek;
    const osszesJegy = kivalasztottHelyek.length;

    while (osszesKedvezmeny > osszesJegy) {
        if (kedvezmenyek.gyerek > 0) kedvezmenyek.gyerek--;
        else if (kedvezmenyek.nyugdijas > 0) kedvezmenyek.nyugdijas--;
        else if (kedvezmenyek.diak > 0) kedvezmenyek.diak--;

        osszesKedvezmeny = kedvezmenyek.diak + kedvezmenyek.nyugdijas + kedvezmenyek.gyerek;
    }
}

function frissitUI() {
    const jegyDbSpan = document.getElementById('jegyDarab');
    if(jegyDbSpan) jegyDbSpan.textContent = kivalasztottHelyek.length;

    const listaContainer = document.getElementById('kijeloltHelyekLista');
    if(listaContainer) {
        listaContainer.innerHTML = '';
        kivalasztottHelyek.forEach(hely => {
            const p = document.createElement('p');
            p.textContent = `${hely.sor}. sor, ${hely.oszlop}. szék`;
            listaContainer.appendChild(p);
        });
    }

    const diakBox = document.getElementById('diakBox');
    const nyugdijasBox = document.getElementById('nyugdijasBox');
    const gyerekBox = document.getElementById('gyerekBox');

    if(diakBox) diakBox.textContent = kedvezmenyek.diak;
    if(nyugdijasBox) nyugdijasBox.textContent = kedvezmenyek.nyugdijas;
    if(gyerekBox) gyerekBox.textContent = kedvezmenyek.gyerek;

    const infoDiv = document.getElementById('kedvezmenyInfoUzenet');
    const osszesKedvezmeny = kedvezmenyek.diak + kedvezmenyek.nyugdijas + kedvezmenyek.gyerek;

    const diakAr = alapAr * (1 - kedvezmenySzazalekok.diak / 100);
    const nyugdijasAr = alapAr * (1 - kedvezmenySzazalekok.nyugdijas / 100);
    const gyerekAr = alapAr * (1 - kedvezmenySzazalekok.gyerek / 100);

    const normalJegyekSzama = kivalasztottHelyek.length - osszesKedvezmeny;

    let teljesAr = (normalJegyekSzama * alapAr) +
        (kedvezmenyek.diak * diakAr) +
        (kedvezmenyek.nyugdijas * nyugdijasAr) +
        (kedvezmenyek.gyerek * gyerekAr);

    const fizetendoSpan = document.getElementById('fizetendoOsszeg');
    if(fizetendoSpan) {
        fizetendoSpan.textContent = Math.round(teljesAr);
    }

    if (infoDiv) {
        if (osszesKedvezmeny > 0) {
            infoDiv.textContent = "Fontos: A kedvezményre jogosító okmányokat (pl. diákigazolvány, igazolvány) hozza magával!";
        } else {
            infoDiv.textContent = "";
        }
    }
}

document.addEventListener("DOMContentLoaded", function() {
    const jegyForm = document.querySelector('.jegy_form');
    if (jegyForm) {
        jegyForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            const hibaDiv = document.getElementById('hibaUzenetfog');

            if (kivalasztottHelyek.length === 0) {
                if(hibaDiv) {
                    hibaDiv.textContent = "Kérlek válassz ki legalább egy helyet!";
                    hibaDiv.scrollIntoView({ behavior: 'smooth', block: 'center' });
                }
                return;
            }
            const adat = {
                vetitesId: vetitesId,
                helyek: kivalasztottHelyek,
                diakDb: kedvezmenyek.diak,
                nyugdijasDb: kedvezmenyek.nyugdijas,
                gyerekDb: kedvezmenyek.gyerek
            };

            try {
                const response = await fetch('/api/foglalas', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(adat)
                });

                if (response.status === 401) {
                    sessionStorage.setItem('pendingHelyek', JSON.stringify(kivalasztottHelyek));
                    sessionStorage.setItem('pendingKedvezmenyek', JSON.stringify(kedvezmenyek));
                    showLoading("Bejelentkezés szükséges! Átirányítás...");
                    setTimeout(() => {
                        window.location.href = '/login';
                    }, 3000);
                    return;
                }

                if (response.ok) {
                    const eredmeny = await response.json();
                    showLoading("Foglalás rögzítve! Visszatérés a műsorhoz...");
                    setTimeout(() => {
                        window.location.href = '/musor';
                    }, 5000);
                } else {
                    const hiba = await response.json();
                    if(hibaDiv) {
                        hibaDiv.style.color = getComputedStyle(document.documentElement).getPropertyValue('--color-error-light').trim();
                        hibaDiv.textContent = hiba.error || "Hiba történt a foglalás során.";
                        hibaDiv.scrollIntoView({ behavior: 'smooth', block: 'center' });
                    }
                }

            } catch (error) {
                console.error('Hiba:', error);
                if(hibaDiv) {
                    hibaDiv.style.color = getComputedStyle(document.documentElement).getPropertyValue('--color-error-light').trim();
                    hibaDiv.textContent = "Kommunikációs hiba a szerverrel.";
                    hibaDiv.scrollIntoView({ behavior: 'smooth', block: 'center' });
                }
            }
        });
    }
});

function handleMusor() {
    window.location.href = "musor";
}