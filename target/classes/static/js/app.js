/**
 * Application de Gestion et Facturation d'Eau Locative
 * Frontend ES6+ modulaire et réactif
 */

const App = (() => {
    // --- ÉTAT GLOBAL DE L'APPLICATION ---
    const state = {
        token: localStorage.getItem('eau_jwt') || null,
        user: localStorage.getItem('eau_user') || null,
        currentSection: 'dashboard',
        appartements: [],
        locataires: [],
        occupations: [],
        facturesGlobales: [],
        facturesLocataires: [],
        selectedPeriodId: null
    };

    // --- CONFIGURATION & CONSTANTES ---
    const MOIS = [
        '', 'Janvier', 'Février', 'Mars', 'Avril', 'Mai', 'Juin',
        'Juillet', 'Août', 'Septembre', 'Octobre', 'Novembre', 'Décembre'
    ];

    const DEVISES = {
        'EUR': { label: 'Euro', symbol: '€' },
        'USD': { label: 'Dollar', symbol: '$' },
        'FCFA': { label: 'Franc CFA', symbol: 'FCFA' }
    };

    // --- NOTIFICATIONS TOAST ---
    function showToast(message, type = 'success') {
        const container = document.getElementById('toastContainer');
        if (!container) return;

        const toast = document.createElement('div');
        toast.className = `custom-toast ${type}`;

        const iconClass = type === 'success' ? 'bi-check-circle-fill text-success' :
                          type === 'danger' ? 'bi-exclamation-triangle-fill text-danger' :
                          type === 'warning' ? 'bi-exclamation-circle-fill text-warning' :
                          'bi-info-circle-fill text-info';

        toast.innerHTML = `
            <i class="bi ${iconClass} fs-5"></i>
            <div class="flex-grow-1">
                <div class="fw-semibold text-capitalize">${type === 'danger' ? 'Erreur' : type === 'warning' ? 'Attention' : 'Information'}</div>
                <div class="small text-secondary">${escapeHtml(message)}</div>
            </div>
            <button type="button" class="btn-close btn-close-sm" onclick="this.parentElement.remove()"></button>
        `;

        container.appendChild(toast);
        setTimeout(() => {
            if (toast.parentElement) {
                toast.style.transition = 'opacity 0.4s ease, transform 0.4s ease';
                toast.style.opacity = '0';
                toast.style.transform = 'translateX(100%)';
                setTimeout(() => toast.remove(), 400);
            }
        }, 4500);
    }

    // --- UTILITAIRES ---
    function escapeHtml(str) {
        if (str === null || str === undefined) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function formatMoney(amount, currencyCode = 'EUR') {
        const val = parseFloat(amount) || 0;
        const info = DEVISES[currencyCode] || { symbol: currencyCode || '€' };
        if (currencyCode === 'FCFA') {
            return Math.round(val).toLocaleString('fr-FR') + ' ' + info.symbol;
        }
        return val.toFixed(2) + ' ' + info.symbol;
    }

    // --- CLIENT API ---
    async function api(endpoint, options = {}) {
        const headers = options.headers || {};
        if (state.token) {
            headers['Authorization'] = 'Bearer ' + state.token;
        }
        if (!(options.body instanceof FormData)) {
            headers['Content-Type'] = 'application/json';
        }
        options.headers = headers;

        try {
            const res = await fetch(endpoint, options);
            if (res.status === 401 || res.status === 403) {
                logout('Votre session a expiré. Veuillez vous reconnecter.');
                throw new Error('Session expirée');
            }
            return res;
        } catch (err) {
            if (err.message === 'Failed to fetch' || err.name === 'TypeError') {
                showToast('Impossible de contacter le serveur (port 8080). Assurez-vous que le backend Spring Boot est démarré.', 'danger');
            }
            throw err;
        }
    }

    // --- AUTHENTIFICATION ---
    async function checkAuth() {
        if (!state.token) {
            showLoginView();
            return;
        }

        try {
            const res = await api('/api/auth/me');
            if (res.ok) {
                const data = await res.json();
                state.user = data.nom || 'admin';
                localStorage.setItem('eau_user', state.user);
                showAppView();
                await loadAllData();
            } else {
                logout();
            }
        } catch (e) {
            logout();
        }
    }

    async function handleLogin(e) {
        if (e) e.preventDefault();
        const usernameInput = document.getElementById('loginUsername');
        const passwordInput = document.getElementById('loginPassword');
        const loginBtn = document.getElementById('btnLoginSubmit');
        const errorAlert = document.getElementById('loginAlert');

        errorAlert.style.display = 'none';
        if (loginBtn) loginBtn.disabled = true;

        const nom = usernameInput.value.trim();
        const password = passwordInput.value;

        try {
            const res = await fetch('/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ nom, password })
            });

            if (!res.ok) {
                let errText = 'Identifiants invalides';
                try {
                    const errObj = await res.json();
                    errText = errObj.message || errObj.error || errText;
                } catch (jsonErr) {}
                throw new Error(errText);
            }

            const data = await res.json();
            state.token = data.token;
            state.user = data.nom;
            localStorage.setItem('eau_jwt', state.token);
            localStorage.setItem('eau_user', state.user);

            const rememberCheckbox = document.getElementById('rememberMe');
            if (rememberCheckbox && rememberCheckbox.checked) {
                localStorage.setItem('eau_remember_user', nom);
            } else {
                localStorage.removeItem('eau_remember_user');
            }

            showAppView();
            showToast(`Connexion réussie ! Bienvenue ${state.user}`);
            await loadAllData();
        } catch (err) {
            errorAlert.textContent = err.message || 'Erreur lors de la connexion';
            errorAlert.style.display = 'block';
        } finally {
            if (loginBtn) loginBtn.disabled = false;
        }
    }

    function quickLoginAdmin() {
        document.getElementById('loginUsername').value = 'admin';
        document.getElementById('loginPassword').value = 'admin123';
        handleLogin(null);
    }

    function resetSession() {
        localStorage.clear();
        sessionStorage.clear();
        state.token = null;
        state.user = null;
        document.getElementById('loginUsername').value = '';
        document.getElementById('loginPassword').value = '';
        const remChk = document.getElementById('rememberMe');
        if (remChk) remChk.checked = false;
        const err = document.getElementById('loginAlert');
        if (err) err.style.display = 'none';
        showLoginView();
        showToast('Cache et session réinitialisés.', 'info');
    }

    function logout(message) {
        state.token = null;
        state.user = null;
        localStorage.removeItem('eau_jwt');
        localStorage.removeItem('eau_user');
        showLoginView();
        if (message) {
            showToast(message, 'warning');
        }
    }

    function showLoginView() {
        document.body.classList.add('login-mode');
        document.getElementById('viewLogin').style.display = 'flex';
        document.getElementById('viewApp').style.display = 'none';
        const navbar = document.getElementById('appNavbar');
        if (navbar) navbar.style.display = 'none';
        const navUser = document.getElementById('navUserBlock');
        if (navUser) navUser.style.display = 'none';

        const savedUser = localStorage.getItem('eau_remember_user');
        if (savedUser) {
            const userInp = document.getElementById('loginUsername');
            if (userInp) userInp.value = savedUser;
            const remChk = document.getElementById('rememberMe');
            if (remChk) remChk.checked = true;
        }
    }

    function showAppView() {
        document.body.classList.remove('login-mode');
        document.getElementById('viewLogin').style.display = 'none';
        document.getElementById('viewApp').style.display = 'block';
        const navbar = document.getElementById('appNavbar');
        if (navbar) navbar.style.display = 'block';
        const navUser = document.getElementById('navUserBlock');
        if (navUser) navUser.style.display = 'flex';
        document.getElementById('navUsernameText').textContent = state.user || 'admin';
    }

    // --- NAVIGATION DES SECTIONS ---
    function navigateTo(sectionId) {
        state.currentSection = sectionId;
        document.querySelectorAll('.app-section').forEach(sec => sec.style.display = 'none');
        const target = document.getElementById('section-' + sectionId);
        if (target) target.style.display = 'block';

        document.querySelectorAll('.nav-link-btn').forEach(btn => {
            btn.classList.toggle('active', btn.dataset.section === sectionId);
        });

        if (sectionId === 'dashboard') renderDashboard();
        if (sectionId === 'factures-globales') renderFacturesGlobales();
        if (sectionId === 'releves') renderRelevesSection();
        if (sectionId === 'factures-locataires') renderFacturesLocataires();
        if (sectionId === 'gestion-locative') renderGestionLocative();
    }

    // --- CHARGEMENT DES DONNÉES DE L'API ---
    async function loadAllData() {
        try {
            await Promise.all([
                loadAppartements(),
                loadLocataires(),
                loadOccupations(),
                loadFacturesGlobales(),
                loadFacturesLocataires()
            ]);
            renderDashboard();
        } catch (e) {
            console.error('Erreur lors du chargement des données:', e);
        }
    }

    async function loadAppartements() {
        const res = await api('/api/appartements');
        if (res.ok) state.appartements = await res.json();
    }

    async function loadLocataires() {
        const res = await api('/api/locataires');
        if (res.ok) state.locataires = await res.json();
    }

    async function loadOccupations() {
        const res = await api('/api/occupations');
        if (res.ok) state.occupations = await res.json();
    }

    async function loadFacturesGlobales() {
        const res = await api('/api/factures-globales');
        if (res.ok) state.facturesGlobales = await res.json();
    }

    async function loadFacturesLocataires() {
        const res = await api('/api/factures-locataires');
        if (res.ok) state.facturesLocataires = await res.json();
    }

    // --- RENDU : DASHBOARD ---
    function renderDashboard() {
        document.getElementById('dashCountAppts').textContent = state.appartements.length;
        document.getElementById('dashCountLocataires').textContent = state.locataires.length;
        document.getElementById('dashCountGlobales').textContent = state.facturesGlobales.length;
        document.getElementById('dashCountFacturesLoc').textContent = state.facturesLocataires.length;

        // Rendu des factures récentes
        const tbody = document.getElementById('dashTableFacturesRecent');
        if (!tbody) return;

        if (state.facturesLocataires.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted py-4">Aucune facture émise pour le moment</td></tr>';
            return;
        }

        const recent = state.facturesLocataires.slice(0, 5);
        tbody.innerHTML = recent.map(f => `
            <tr>
                <td><strong>FL-${String(f.idFactureLoc).padStart(4, '0')}</strong></td>
                <td><span class="badge bg-light text-dark border">${f.moisNom || MOIS[f.mois]} ${f.annee}</span></td>
                <td>Appartement <strong>${escapeHtml(f.numeroAppartement)}</strong></td>
                <td>${f.nomLocataire ? `${escapeHtml(f.prenomLocataire)} ${escapeHtml(f.nomLocataire.toUpperCase())}` : '<span class="text-muted">Inoccupé</span>'}</td>
                <td><strong class="text-primary">${formatMoney(f.montantTotal, f.devise)}</strong></td>
                <td>
                    <button class="btn btn-sm btn-outline-danger" onclick="App.downloadPdf(${f.idFactureLoc})">
                        <i class="bi bi-file-earmark-pdf"></i> PDF
                    </button>
                </td>
            </tr>
        `).join('');
    }

    // --- RENDU & ACTIONS : FACTURES GLOBALES ---
    function onDeviseChange() {
        const select = document.getElementById('fgDevise');
        const code = select ? select.value : 'EUR';
        const symb = (DEVISES[code] || {}).symbol || '€';
        const lblPrix = document.getElementById('lblPrixM3');
        const lblFixe = document.getElementById('lblMontantFixe');
        if (lblPrix) lblPrix.textContent = `Prix du m³ (${symb})`;
        if (lblFixe) lblFixe.textContent = `Montant Fixe TVA + Compteur (${symb})`;
    }

    function renderFacturesGlobales() {
        const tbody = document.getElementById('tableFacturesGlobales');
        if (!tbody) return;

        if (state.facturesGlobales.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">Aucune facture globale enregistrée</td></tr>';
            return;
        }

        tbody.innerHTML = state.facturesGlobales.map(fg => `
            <tr>
                <td><span class="badge bg-primary fs-6">${fg.moisNom || MOIS[fg.mois]} ${fg.annee}</span></td>
                <td><span class="badge bg-secondary">${fg.devise || 'EUR'}</span></td>
                <td><strong>${formatMoney(fg.prixM3, fg.devise)} / m³</strong></td>
                <td>${formatMoney(fg.montantlocCompteurTva, fg.devise)}</td>
                <td>${fg.nombreReleves || 0} relevé(s)</td>
                <td><span class="badge bg-success">${fg.nombreFacturesGenerees || 0} facture(s)</span></td>
                <td class="text-end">
                    <button class="btn btn-sm btn-primary me-1" onclick="App.selectGlobaleForReleves(${fg.idFacGlobale})" title="Saisir index">
                        <i class="bi bi-speedometer2"></i> Index
                    </button>
                    <button class="btn btn-sm btn-success me-1" onclick="App.generateAllFactures(${fg.idFacGlobale})" title="Calculer toutes les factures">
                        <i class="bi bi-gear-fill"></i> Calculer
                    </button>
                    <button class="btn btn-sm btn-outline-danger" onclick="App.deleteFactureGlobale(${fg.idFacGlobale})" title="Supprimer">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            </tr>
        `).join('');
    }

    async function handleCreateFactureGlobale(e) {
        e.preventDefault();
        const mois = parseInt(document.getElementById('fgMois').value);
        const annee = parseInt(document.getElementById('fgAnnee').value);
        const prixM3 = parseFloat(document.getElementById('fgPrixM3').value);
        const montantFixe = parseFloat(document.getElementById('fgMontantFixe').value);
        const devise = document.getElementById('fgDevise').value;

        if (!annee || isNaN(annee) || annee < 2000 || annee > 2099 || String(annee).length !== 4) {
            showToast('L\'année doit comporter exactement 4 chiffres (entre 2000 et 2099).', 'danger');
            document.getElementById('fgAnnee').focus();
            return;
        }

        try {
            const res = await api('/api/factures-globales', {
                method: 'POST',
                body: JSON.stringify({
                    mois: mois,
                    annee: annee,
                    prixM3: prixM3,
                    montantlocCompteurTva: montantFixe,
                    devise: devise
                })
            });

            if (!res.ok) {
                const err = await res.json();
                throw new Error(err.message || 'Erreur lors de la création');
            }

            const data = await res.json();
            showToast(`Facture globale ${data.moisNom || MOIS[mois]} ${annee} enregistrée avec succès en ${data.devise} !`);
            document.getElementById('formFactureGlobale').reset();
            initDateDefaults();
            await loadFacturesGlobales();
            renderFacturesGlobales();
            renderDashboard();
        } catch (err) {
            showToast(err.message, 'danger');
        }
    }

    async function deleteFactureGlobale(id) {
        if (!confirm('Confirmez-vous la suppression de cette facture globale ?')) return;

        try {
            const res = await api(`/api/factures-globales/${id}`, { method: 'DELETE' });
            if (res.ok) {
                showToast('Facture globale supprimée avec succès.');
                await loadFacturesGlobales();
                await loadFacturesLocataires();
                renderFacturesGlobales();
                renderDashboard();
            } else {
                const err = await res.json();
                showToast(err.message || 'Impossible de supprimer cette facture globale.', 'danger');
            }
        } catch (e) {
            showToast(e.message, 'danger');
        }
    }

    // --- RENDU & ACTIONS : RELEVÉS D'INDEX ---
    function selectGlobaleForReleves(idFacGlobale) {
        state.selectedPeriodId = idFacGlobale;
        navigateTo('releves');
        const selForm = document.getElementById('releveFactureGlobaleSelect');
        const selFilter = document.getElementById('filterReleveGlobaleSelect');
        if (selForm) selForm.value = idFacGlobale;
        if (selFilter) selFilter.value = idFacGlobale;
        loadRelevesForSelectedGlobale();
    }

    function renderRelevesSection() {
        // Dropdown Formulaire
        const selForm = document.getElementById('releveFactureGlobaleSelect');
        if (selForm) {
            selForm.innerHTML = '<option value="">Sélectionner une période...</option>' +
                state.facturesGlobales.map(fg => `
                    <option value="${fg.idFacGlobale}">${fg.moisNom || MOIS[fg.mois]} ${fg.annee} (${formatMoney(fg.prixM3, fg.devise)}/m³)</option>
                `).join('');
            if (state.selectedPeriodId) selForm.value = state.selectedPeriodId;
        }

        // Dropdown Filtre
        const selFilter = document.getElementById('filterReleveGlobaleSelect');
        if (selFilter) {
            selFilter.innerHTML = '<option value="">Toutes les périodes</option>' +
                state.facturesGlobales.map(fg => `
                    <option value="${fg.idFacGlobale}">${fg.moisNom || MOIS[fg.mois]} ${fg.annee}</option>
                `).join('');
            if (state.selectedPeriodId) selFilter.value = state.selectedPeriodId;
        }

        // Dropdown Appartements
        const selAppt = document.getElementById('releveAppartementSelect');
        if (selAppt) {
            selAppt.innerHTML = '<option value="">Sélectionner un appartement...</option>' +
                state.appartements.map(a => `
                    <option value="${a.idAppartement}">${escapeHtml(a.numero)} - ${escapeHtml(a.description || 'Appartement')}</option>
                `).join('');
        }

        loadRelevesForSelectedGlobale();
    }

    async function onAppartementSelectedForReleve() {
        const apptId = document.getElementById('releveAppartementSelect').value;
        const ancienInput = document.getElementById('releveAncienIndex');
        if (!apptId) return;

        try {
            const res = await api(`/api/appartements/${apptId}/dernier-index`);
            if (res.ok) {
                const data = await res.json();
                ancienInput.value = data.dernierIndex !== undefined ? data.dernierIndex : 0;
                calculateConsoPreview();
            }
        } catch (e) {
            console.error(e);
        }
    }

    function calculateConsoPreview() {
        const ancien = parseFloat(document.getElementById('releveAncienIndex').value) || 0;
        const nouvel = parseFloat(document.getElementById('releveNouvelIndex').value) || 0;
        const previewBox = document.getElementById('consoPreviewBox');
        const previewVal = document.getElementById('consoPreviewValue');

        if (nouvel >= ancien && document.getElementById('releveNouvelIndex').value.trim() !== '') {
            previewBox.style.display = 'block';
            previewVal.textContent = (nouvel - ancien).toFixed(2);
        } else {
            previewBox.style.display = 'none';
        }
    }

    async function handleCreateReleve(e) {
        e.preventDefault();
        const idFacGlobale = parseInt(document.getElementById('releveFactureGlobaleSelect').value);
        const idAppartement = parseInt(document.getElementById('releveAppartementSelect').value);
        const ancienIndex = parseFloat(document.getElementById('releveAncienIndex').value);
        const nouvelIndex = parseFloat(document.getElementById('releveNouvelIndex').value);

        if (nouvelIndex < ancienIndex) {
            showToast('Le nouvel index ne peut pas être inférieur à l\'ancien index.', 'danger');
            return;
        }

        try {
            const res = await api('/api/releves?autoGenererFacture=true', {
                method: 'POST',
                body: JSON.stringify({
                    idFacGlobale,
                    idAppartement,
                    ancienIndex,
                    nouvelIndex
                })
            });

            if (!res.ok) {
                const err = await res.json();
                throw new Error(err.message || 'Erreur lors de l\'enregistrement du relevé');
            }

            const data = await res.json();
            showToast(`Relevé validé ! Conso : ${data.consommation} m³. Facture individuelle générée : ${formatMoney(data.montantTotal, data.devise)}`);

            document.getElementById('releveNouvelIndex').value = '';
            document.getElementById('consoPreviewBox').style.display = 'none';

            state.selectedPeriodId = idFacGlobale;
            const filterSel = document.getElementById('filterReleveGlobaleSelect');
            if (filterSel) filterSel.value = idFacGlobale;

            await loadFacturesGlobales();
            await loadFacturesLocataires();
            loadRelevesForSelectedGlobale();
            renderDashboard();
        } catch (err) {
            showToast(err.message, 'danger');
        }
    }

    async function loadRelevesForSelectedGlobale() {
        const filterSel = document.getElementById('filterReleveGlobaleSelect');
        const idFacGlobale = filterSel ? filterSel.value : '';
        const tbody = document.getElementById('tableRelevesBody');
        if (!tbody) return;

        if (!idFacGlobale) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">Sélectionnez une période pour afficher les relevés correspondants</td></tr>';
            return;
        }

        try {
            const res = await api(`/api/releves/facture-globale/${idFacGlobale}`);
            if (res.ok) {
                const releves = await res.json();
                if (releves.length === 0) {
                    tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">Aucun relevé enregistré pour cette période</td></tr>';
                    return;
                }

                tbody.innerHTML = releves.map(r => `
                    <tr>
                        <td><strong>Appt ${escapeHtml(r.numeroAppartement)}</strong></td>
                        <td>${r.moisNom || MOIS[r.mois]} ${r.annee}</td>
                        <td>${parseFloat(r.ancienIndex).toFixed(2)} m³</td>
                        <td>${parseFloat(r.nouvelIndex).toFixed(2)} m³</td>
                        <td><span class="badge bg-info text-dark">${parseFloat(r.consommation).toFixed(2)} m³</span></td>
                        <td><strong>${r.montantTotal ? formatMoney(r.montantTotal, r.devise) : '-'}</strong></td>
                        <td class="text-end">
                            ${r.idFactureLoc ? `
                                <button class="btn btn-sm btn-outline-danger" onclick="App.downloadPdf(${r.idFactureLoc})">
                                    <i class="bi bi-file-earmark-pdf"></i> PDF
                                </button>
                            ` : `
                                <button class="btn btn-sm btn-primary" onclick="App.generateFactureForReleve(${r.idReleve})">
                                    Générer
                                </button>
                            `}
                        </td>
                    </tr>
                `).join('');
            }
        } catch (e) {
            console.error(e);
        }
    }

    async function generateFactureForReleve(idReleve) {
        try {
            const res = await api(`/api/factures-locataires/generer/${idReleve}`, { method: 'POST' });
            if (res.ok) {
                showToast('Facture individuelle calculée et générée !');
                await loadFacturesGlobales();
                await loadFacturesLocataires();
                loadRelevesForSelectedGlobale();
                renderDashboard();
            }
        } catch (e) {
            showToast(e.message, 'danger');
        }
    }

    async function generateAllFactures(idFacGlobale) {
        try {
            const res = await api(`/api/factures-locataires/generer-globale/${idFacGlobale}`, { method: 'POST' });
            if (res.ok) {
                const list = await res.json();
                showToast(`${list.length} facture(s) individuelle(s) générée(s) avec succès !`);
                await loadFacturesGlobales();
                await loadFacturesLocataires();
                renderFacturesGlobales();
                renderDashboard();
            }
        } catch (e) {
            showToast(e.message, 'danger');
        }
    }

    // --- RENDU & ACTIONS : FACTURES LOCATAIRES ---
    function renderFacturesLocataires() {
        const tbody = document.getElementById('tableFacturesLoc');
        if (!tbody) return;

        if (state.facturesLocataires.length === 0) {
            tbody.innerHTML = '<tr><td colspan="10" class="text-center text-muted py-4">Aucune facture locataire disponible</td></tr>';
            return;
        }

        tbody.innerHTML = state.facturesLocataires.map(f => `
            <tr>
                <td><strong>FL-${String(f.idFactureLoc).padStart(4, '0')}</strong></td>
                <td><span class="badge bg-light text-dark border">${f.moisNom || MOIS[f.mois]} ${f.annee}</span></td>
                <td><strong>Appt ${escapeHtml(f.numeroAppartement)}</strong></td>
                <td>${f.nomLocataire ? `${escapeHtml(f.prenomLocataire)} ${escapeHtml(f.nomLocataire.toUpperCase())}` : '<span class="text-muted">Non assigné</span>'}</td>
                <td><span class="badge bg-info text-dark">${parseFloat(f.consommation).toFixed(2)} m³</span></td>
                <td>${formatMoney(f.partVariable, f.devise)}</td>
                <td>${formatMoney(f.montantFixe, f.devise)}</td>
                <td><strong class="text-primary fs-6">${formatMoney(f.montantTotal, f.devise)}</strong></td>
                <td>
                    <span class="badge ${f.statut === 'archivee' ? 'bg-secondary' : 'bg-success'}">
                        ${f.statut}
                    </span>
                </td>
                <td class="text-end">
                    <button class="btn btn-sm btn-danger d-inline-flex align-items-center gap-1" onclick="App.downloadPdf(${f.idFactureLoc})">
                        <i class="bi bi-file-earmark-pdf"></i> Télécharger PDF
                    </button>
                </td>
            </tr>
        `).join('');
    }

    function downloadPdf(idFactureLoc) {
        showToast('Génération du document PDF en cours...', 'info');
        fetch(`/api/factures-locataires/${idFactureLoc}/pdf`, {
            headers: { 'Authorization': 'Bearer ' + state.token }
        })
        .then(res => {
            if (!res.ok) throw new Error('Impossible de générer le document PDF');
            return res.blob();
        })
        .then(blob => {
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `facture_eau_${idFactureLoc}.pdf`;
            document.body.appendChild(a);
            a.click();
            a.remove();
            window.URL.revokeObjectURL(url);
            showToast('Facture PDF téléchargée avec succès !');
        })
        .catch(err => {
            showToast(err.message, 'danger');
        });
    }

    // --- RENDU & ACTIONS : GESTION LOCATIVE ---
    function renderGestionLocative() {
        renderAppartementsTable();
        renderLocatairesTable();
        renderOccupationsTable();
    }

    function renderAppartementsTable() {
        const tbody = document.getElementById('tableAppartements');
        if (!tbody) return;

        if (state.appartements.length === 0) {
            tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted py-3">Aucun appartement enregistré</td></tr>';
            return;
        }

        tbody.innerHTML = state.appartements.map(a => `
            <tr>
                <td><strong>${escapeHtml(a.numero)}</strong></td>
                <td>${escapeHtml(a.description || '-')}</td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="App.openEditAppartement(${a.idAppartement}, '${escapeHtml(a.numero)}', '${escapeHtml(a.description || '')}')">
                        <i class="bi bi-pencil"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-danger" onclick="App.deleteAppartement(${a.idAppartement}, '${escapeHtml(a.numero)}')">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            </tr>
        `).join('');
    }

    function openAddAppartement() {
        document.getElementById('modalApptId').value = '';
        document.getElementById('modalApptNumero').value = '';
        document.getElementById('modalApptDesc').value = '';
        document.getElementById('modalApptTitle').innerHTML = '<i class="bi bi-building-add text-primary"></i> Ajouter un Appartement';
        new bootstrap.Modal(document.getElementById('modalAppartement')).show();
    }

    function openEditAppartement(id, numero, desc) {
        document.getElementById('modalApptId').value = id;
        document.getElementById('modalApptNumero').value = numero;
        document.getElementById('modalApptDesc').value = desc;
        document.getElementById('modalApptTitle').innerHTML = '<i class="bi bi-pencil-square text-primary"></i> Modifier l\'Appartement';
        new bootstrap.Modal(document.getElementById('modalAppartement')).show();
    }

    async function handleSaveAppartement(e) {
        e.preventDefault();
        const id = document.getElementById('modalApptId').value;
        const numero = document.getElementById('modalApptNumero').value.trim();
        const description = document.getElementById('modalApptDesc').value.trim();

        const method = id ? 'PUT' : 'POST';
        const url = id ? `/api/appartements/${id}` : '/api/appartements';

        try {
            const res = await api(url, {
                method: method,
                body: JSON.stringify({ numero, description })
            });

            if (!res.ok) {
                const err = await res.json();
                throw new Error(err.message || 'Erreur lors de l\'enregistrement');
            }

            showToast(id ? 'Appartement mis à jour !' : 'Appartement ajouté !');
            bootstrap.Modal.getInstance(document.getElementById('modalAppartement')).hide();
            await loadAppartements();
            renderAppartementsTable();
            renderDashboard();
        } catch (err) {
            showToast(err.message, 'danger');
        }
    }

    async function deleteAppartement(id, numero) {
        if (!confirm(`Confirmez-vous la suppression de l'appartement '${numero}' ?\nTous les contrats et relevés associés seront également supprimés.`)) return;

        try {
            const res = await api(`/api/appartements/${id}`, { method: 'DELETE' });
            if (res.ok) {
                showToast(`Appartement '${numero}' supprimé avec succès !`);
                await loadAppartements();
                await loadOccupations();
                await loadFacturesLocataires();
                if (state.selectedGlobaleId) {
                    await loadRelevesForSelectedGlobale();
                }
                renderAppartementsTable();
                renderOccupationsTable();
                renderDashboard();
            } else {
                let msg = 'Impossible de supprimer cet appartement.';
                try {
                    const err = await res.json();
                    msg = err.message || msg;
                } catch (_) {}
                showToast(msg, 'danger');
            }
        } catch (err) {
            showToast(err.message, 'danger');
        }
    }

    function renderLocatairesTable() {
        const tbody = document.getElementById('tableLocataires');
        if (!tbody) return;

        if (state.locataires.length === 0) {
            tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted py-3">Aucun locataire enregistré</td></tr>';
            return;
        }

        tbody.innerHTML = state.locataires.map(l => `
            <tr>
                <td><strong>${escapeHtml(l.nom)}</strong> ${escapeHtml(l.prenom)}</td>
                <td>${escapeHtml(l.contact || '-')}</td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="App.openEditLocataire(${l.idLocataire}, '${escapeHtml(l.nom)}', '${escapeHtml(l.prenom)}', '${escapeHtml(l.contact || '')}')">
                        <i class="bi bi-pencil"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-danger" onclick="App.deleteLocataire(${l.idLocataire}, '${escapeHtml(l.nom)} ${escapeHtml(l.prenom)}')">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            </tr>
        `).join('');
    }

    function openAddLocataire() {
        document.getElementById('modalLocId').value = '';
        document.getElementById('modalLocNom').value = '';
        document.getElementById('modalLocPrenom').value = '';
        document.getElementById('modalLocContact').value = '';
        document.getElementById('modalLocTitle').innerHTML = '<i class="bi bi-person-plus text-primary"></i> Ajouter un Locataire';
        new bootstrap.Modal(document.getElementById('modalLocataire')).show();
    }

    function openEditLocataire(id, nom, prenom, contact) {
        document.getElementById('modalLocId').value = id;
        document.getElementById('modalLocNom').value = nom;
        document.getElementById('modalLocPrenom').value = prenom;
        document.getElementById('modalLocContact').value = contact;
        document.getElementById('modalLocTitle').innerHTML = '<i class="bi bi-pencil-square text-primary"></i> Modifier le Locataire';
        new bootstrap.Modal(document.getElementById('modalLocataire')).show();
    }

    async function handleSaveLocataire(e) {
        e.preventDefault();
        const id = document.getElementById('modalLocId').value;
        const nom = document.getElementById('modalLocNom').value.trim();
        const prenom = document.getElementById('modalLocPrenom').value.trim();
        const contact = document.getElementById('modalLocContact').value.trim();

        const method = id ? 'PUT' : 'POST';
        const url = id ? `/api/locataires/${id}` : '/api/locataires';

        try {
            const res = await api(url, {
                method: method,
                body: JSON.stringify({ nom, prenom, contact })
            });

            if (!res.ok) {
                const err = await res.json();
                throw new Error(err.message || 'Erreur lors de l\'enregistrement');
            }

            showToast(id ? 'Locataire mis à jour !' : 'Locataire enregistré !');
            bootstrap.Modal.getInstance(document.getElementById('modalLocataire')).hide();
            await loadLocataires();
            renderLocatairesTable();
            renderDashboard();
        } catch (err) {
            showToast(err.message, 'danger');
        }
    }

    async function deleteLocataire(id, nom) {
        if (!confirm(`Confirmez-vous la suppression du locataire '${nom}' ?\nTous les contrats d'occupation associés seront également clôturés automatiquement.`)) return;

        try {
            const res = await api(`/api/locataires/${id}`, { method: 'DELETE' });
            if (res.ok) {
                showToast(`Locataire '${nom}' supprimé avec succès !`);
                await loadLocataires();
                await loadOccupations();
                renderLocatairesTable();
                renderOccupationsTable();
                renderDashboard();
            } else {
                let msg = 'Impossible de supprimer ce locataire.';
                try {
                    const err = await res.json();
                    msg = err.message || msg;
                } catch (_) {}
                showToast(msg, 'danger');
            }
        } catch (err) {
            showToast(err.message, 'danger');
        }
    }

    function renderOccupationsTable() {
        const tbody = document.getElementById('tableOccupations');
        if (!tbody) return;

        if (state.occupations.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-3">Aucune occupation enregistrée</td></tr>';
            return;
        }

        tbody.innerHTML = state.occupations.map(o => `
            <tr>
                <td><strong>Appt ${escapeHtml(o.numeroAppartement)}</strong></td>
                <td>${escapeHtml(o.nomLocataire)} ${escapeHtml(o.prenomLocataire)}</td>
                <td>${o.dateDebut}</td>
                <td>${o.dateFin ? o.dateFin : '<span class="badge bg-success">En cours</span>'}</td>
                <td class="text-end">
                    ${!o.dateFin ? `
                        <button class="btn btn-sm btn-outline-warning me-1" title="Clôturer le bail" onclick="App.libererOccupation(${o.idAppartement}, ${o.idLocataire}, '${o.dateDebut}')">
                            <i class="bi bi-door-open"></i> Libérer
                        </button>
                    ` : '<span class="badge bg-secondary me-1">Terminée</span>'}
                    <button class="btn btn-sm btn-outline-danger" title="Supprimer cet enregistrement d\'occupation" onclick="App.deleteOccupation(${o.idAppartement}, ${o.idLocataire}, '${o.dateDebut}')">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            </tr>
        `).join('');
    }

    function updateAvailableAppartementsForDate(selectedDate) {
        const selAppt = document.getElementById('modalOccAppt');
        if (!selAppt) return;

        const dateRef = selectedDate ? selectedDate : new Date().toISOString().split('T')[0];

        // Identifier les appartements occupés à la date choisie (o.dateDebut <= dateRef && (!o.dateFin || o.dateFin >= dateRef))
        const occupiedApptIds = new Set(
            state.occupations
                .filter(o => o.dateDebut <= dateRef && (!o.dateFin || o.dateFin >= dateRef))
                .map(o => o.idAppartement)
        );

        // Ne proposer que les appartements libres pour cette date
        const freeAppts = state.appartements.filter(a => !occupiedApptIds.has(a.idAppartement));

        if (freeAppts.length === 0) {
            selAppt.innerHTML = '<option value="">-- Aucun appartement disponible pour cette date --</option>';
        } else {
            selAppt.innerHTML = '<option value="">Sélectionner un appartement libre...</option>' +
                freeAppts.map(a => `<option value="${a.idAppartement}">${escapeHtml(a.numero)} - ${escapeHtml(a.description || 'Appartement libre')}</option>`).join('');
        }
    }

    function onOccDateDebutChange() {
        const val = document.getElementById('modalOccDateDebut').value;
        updateAvailableAppartementsForDate(val);
    }

    function openAddOccupation() {
        const selLoc = document.getElementById('modalOccLoc');
        const inputDate = document.getElementById('modalOccDateDebut');

        // La date de début de bail doit être choisie librement par l'utilisateur
        inputDate.value = '';

        selLoc.innerHTML = '<option value="">Sélectionner un locataire...</option>' +
            state.locataires.map(l => `<option value="${l.idLocataire}">${escapeHtml(l.nom)} ${escapeHtml(l.prenom)}</option>`).join('');

        updateAvailableAppartementsForDate(null);

        new bootstrap.Modal(document.getElementById('modalOccupation')).show();
    }

    async function handleSaveOccupation(e) {
        e.preventDefault();
        const idAppartement = parseInt(document.getElementById('modalOccAppt').value);
        const idLocataire = parseInt(document.getElementById('modalOccLoc').value);
        const dateDebut = document.getElementById('modalOccDateDebut').value;

        if (!dateDebut) {
            showToast('Veuillez sélectionner la date de début du bail.', 'warning');
            return;
        }
        if (!idAppartement || isNaN(idAppartement)) {
            showToast('Veuillez sélectionner un appartement disponible.', 'warning');
            return;
        }
        if (!idLocataire || isNaN(idLocataire)) {
            showToast('Veuillez sélectionner un locataire.', 'warning');
            return;
        }

        try {
            const res = await api('/api/occupations', {
                method: 'POST',
                body: JSON.stringify({ idAppartement, idLocataire, dateDebut })
            });

            if (!res.ok) {
                const err = await res.json();
                throw new Error(err.message || 'Erreur lors de l\'assignation');
            }

            showToast('Locataire assigné à l\'appartement avec succès !');
            bootstrap.Modal.getInstance(document.getElementById('modalOccupation')).hide();
            await loadOccupations();
            await loadFacturesLocataires();
            renderOccupationsTable();
            renderFacturesLocataires();
        } catch (err) {
            showToast(err.message, 'danger');
        }
    }

    async function libererOccupation(idAppartement, idLocataire, dateDebut) {
        const dateFin = prompt('Date de fin d\'occupation (format AAAA-MM-JJ) :', new Date().toISOString().split('T')[0]);
        if (!dateFin) return;

        try {
            const res = await api(`/api/occupations/liberer?idAppartement=${idAppartement}&idLocataire=${idLocataire}&dateDebut=${dateDebut}&dateFin=${dateFin}`, {
                method: 'POST'
            });

            if (res.ok) {
                showToast('Occupation clôturée avec succès !');
                await loadOccupations();
                await loadFacturesLocataires();
                renderOccupationsTable();
                renderFacturesLocataires();
            } else {
                const err = await res.json();
                showToast(err.message || 'Erreur lors de la libération', 'danger');
            }
        } catch (err) {
            showToast(err.message, 'danger');
        }
    }

    async function deleteOccupation(idAppartement, idLocataire, dateDebut) {
        if (!confirm(`Confirmez-vous la suppression de cette occupation débutant le ${dateDebut} ?`)) return;

        try {
            const res = await api(`/api/occupations?idAppartement=${idAppartement}&idLocataire=${idLocataire}&dateDebut=${dateDebut}`, {
                method: 'DELETE'
            });

            if (res.ok) {
                showToast('Occupation supprimée avec succès !');
                await loadOccupations();
                await loadFacturesLocataires();
                renderOccupationsTable();
                renderFacturesLocataires();
            } else {
                const err = await res.json();
                showToast(err.message || 'Erreur lors de la suppression', 'danger');
            }
        } catch (err) {
            showToast(err.message, 'danger');
        }
    }

    function initDateDefaults() {
        const now = new Date();
        const moisSel = document.getElementById('fgMois');
        const anneeInput = document.getElementById('fgAnnee');
        if (moisSel) moisSel.value = now.getMonth() + 1;
        if (anneeInput) anneeInput.value = now.getFullYear();
        onDeviseChange();
    }

    // --- INITIALISATION AU CHARGEMENT ---
    function init() {
        initDateDefaults();
        checkAuth();
    }

    document.addEventListener('DOMContentLoaded', init);

    // --- API PUBLIQUE ---
    return {
        handleLogin,
        quickLoginAdmin,
        resetSession,
        logout,
        navigateTo,
        onDeviseChange,
        handleCreateFactureGlobale,
        deleteFactureGlobale,
        selectGlobaleForReleves,
        onAppartementSelectedForReleve,
        calculateConsoPreview,
        handleCreateReleve,
        loadRelevesForSelectedGlobale,
        generateFactureForReleve,
        generateAllFactures,
        downloadPdf,
        openAddAppartement,
        openEditAppartement,
        handleSaveAppartement,
        deleteAppartement,
        openAddLocataire,
        openEditLocataire,
        handleSaveLocataire,
        deleteLocataire,
        openAddOccupation,
        onOccDateDebutChange,
        handleSaveOccupation,
        libererOccupation,
        deleteOccupation
    };
})();
