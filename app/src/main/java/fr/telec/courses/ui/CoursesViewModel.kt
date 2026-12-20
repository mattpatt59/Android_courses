package fr.telec.courses.ui

import android.content.ContentResolver
import android.database.sqlite.SQLiteConstraintException
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.telec.courses.AppConfig
import fr.telec.courses.BuildConfig
import fr.telec.courses.data.CoursesDao
import fr.telec.courses.data.MiseAJour
import fr.telec.courses.data.Produit
import fr.telec.courses.data.ProduitBesoin
import fr.telec.courses.data.Rayon
import fr.telec.courses.data.Sauvegarde
import fr.telec.courses.logique.Listes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Unique ViewModel de l'appli : expose les données observées et toutes les
 * actions des écrans. Les règles métier sont dans logique/ et dans le DAO.
 */
class CoursesViewModel(private val dao: CoursesDao) : ViewModel() {

    private val delaiArret = 5_000L

    val rayons: StateFlow<List<Rayon>> = dao.observerRayons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(delaiArret), emptyList())

    val produits: StateFlow<List<ProduitBesoin>> = dao.observerProduits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(delaiArret), emptyList())

    /** Rayons repliés en mode Achat (en mémoire seulement : Q7, simple replier / déplier). */
    private val _rayonsReplies = MutableStateFlow<Set<Long>>(emptySet())
    val rayonsReplies: StateFlow<Set<Long>> = _rayonsReplies.asStateFlow()

    /** Sauvegarde lue et contrôlée, en attente de la confirmation d'import. */
    private val _importEnAttente = MutableStateFlow<Sauvegarde.Contenu?>(null)
    val importEnAttente: StateFlow<Sauvegarde.Contenu?> = _importEnAttente.asStateFlow()

    /** Messages courts affichés en bas d'écran (snackbar). */
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    private fun informer(message: String) {
        _messages.trySend(message)
    }

    // ------------------------------------------------------------------ Inventaire (F1)

    fun changerAffichage(rayon: Rayon) {
        viewModelScope.launch { dao.changerAffichage(rayon.id, Listes.modeSuivant(rayon.affichage)) }
    }

    /** Boutons − / + : sens = −1 ou +1. */
    fun changerStock(produit: Produit, sens: Int) {
        viewModelScope.launch { dao.ajouterAuStock(produit.id, sens * produit.pas) }
    }

    fun fixerStock(id: Long, stock: Double) {
        viewModelScope.launch { dao.fixerStock(id, stock) }
    }

    fun fixerSeuilCible(id: Long, seuil: Double, cible: Double) {
        viewModelScope.launch { dao.fixerSeuilCible(id, seuil, cible) }
    }

    fun fixerPonctuel(id: Long, ponctuel: Double) {
        viewModelScope.launch { dao.fixerPonctuel(id, ponctuel) }
    }

    // ------------------------------------------------------------------ Achat (F2)

    fun basculerRayonAchat(rayonId: Long) {
        val actuels = _rayonsReplies.value
        if (actuels.contains(rayonId)) {
            _rayonsReplies.value = actuels - rayonId
        } else {
            _rayonsReplies.value = actuels + rayonId
        }
    }

    fun basculerAchat(id: Long) {
        viewModelScope.launch { dao.basculerAchat(id) }
    }

    fun acheterQuantite(id: Long, quantite: Double) {
        viewModelScope.launch { dao.acheterQuantite(id, quantite) }
    }

    fun terminerCourses() {
        viewModelScope.launch {
            val nb = dao.terminerCourses()
            informer("Courses terminées : $nb article(s) retiré(s) de la liste.")
        }
    }

    /** Écran « Besoin ponctuel » : force le besoin d'un produit existant. */
    fun ajouterPonctuel(id: Long, quantite: Double, surSucces: () -> Unit) {
        viewModelScope.launch {
            dao.fixerPonctuel(id, quantite)
            surSucces()
        }
    }

    /** Écran « Besoin ponctuel » : crée le produit à la volée (seuil et cible à 0). */
    fun creerProduitPonctuel(nom: String, rayonId: Long, quantite: Double, surSucces: () -> Unit) {
        viewModelScope.launch {
            dao.insererProduit(Produit(rayonId = rayonId, nom = nom.trim(), ponctuel = quantite))
            informer("« ${nom.trim()} » créé et ajouté à la liste.")
            surSucces()
        }
    }

    // ------------------------------------------------------------------ Fiche produit (F3)

    suspend fun lireProduit(id: Long): Produit? {
        return dao.produit(id)
    }

    /** Création (id = 0) ou modification. Le produit est supposé déjà validé. */
    fun enregistrerProduit(produit: Produit, surSucces: () -> Unit) {
        viewModelScope.launch {
            if (produit.id == 0L) {
                dao.insererProduit(produit)
                informer("Produit « ${produit.nom} » créé.")
            } else {
                // Relit l'état du caddie : il a pu changer pendant que la fiche était ouverte
                val actuel = dao.produit(produit.id)
                if (actuel == null) {
                    informer("Ce produit a été supprimé entre-temps.")
                    surSucces()
                    return@launch
                }
                dao.modifierProduit(
                    produit.copy(
                        checked = actuel.checked,
                        qteAchetee = actuel.qteAchetee,
                        ponctuelAvant = actuel.ponctuelAvant,
                    ),
                )
            }
            surSucces()
        }
    }

    fun supprimerProduit(produit: Produit, surSucces: () -> Unit) {
        viewModelScope.launch {
            dao.supprimerProduit(produit)
            informer("Produit « ${produit.nom} » supprimé.")
            surSucces()
        }
    }

    // ------------------------------------------------------------------ Rayons (F4)

    /** Renvoie un message d'erreur, ou null si le nom est libre. */
    fun controlerNomRayon(nom: String, idExclu: Long): String? {
        val propre = nom.trim()
        if (propre.isEmpty()) {
            return "Le nom du rayon est obligatoire."
        }
        val doublon = rayons.value.any { it.id != idExclu && it.nom.equals(propre, ignoreCase = true) }
        if (doublon) {
            return "Le rayon « $propre » existe déjà."
        }
        return null
    }

    fun creerRayon(nom: String) {
        viewModelScope.launch {
            try {
                dao.insererRayon(Rayon(nom = nom.trim(), ordre = dao.ordreMaxRayon() + 1))
            } catch (e: SQLiteConstraintException) {
                informer("Le rayon « ${nom.trim()} » existe déjà.")
            }
        }
    }

    fun renommerRayon(rayon: Rayon, nom: String) {
        viewModelScope.launch {
            try {
                dao.modifierRayon(rayon.copy(nom = nom.trim()))
            } catch (e: SQLiteConstraintException) {
                informer("Le rayon « ${nom.trim()} » existe déjà.")
            }
        }
    }

    fun supprimerRayon(rayon: Rayon) {
        viewModelScope.launch {
            if (dao.nbProduitsDuRayon(rayon.id) > 0) {
                informer("Le rayon « ${rayon.nom} » n'est pas vide.")
                return@launch
            }
            dao.supprimerRayon(rayon)
            informer("Rayon « ${rayon.nom} » supprimé.")
        }
    }

    fun reordonnerRayons(idsDansLOrdre: List<Long>) {
        viewModelScope.launch { dao.reordonnerRayons(idsDansLOrdre) }
    }

    // ------------------------------------------------------------------ Sauvegarde (F5)

    fun nomFichierExport(): String {
        return AppConfig.PREFIXE_FICHIER_SAUVEGARDE + LocalDate.now() + ".json"
    }

    fun exporter(resolver: ContentResolver, destination: Uri) {
        viewModelScope.launch {
            try {
                val json = Sauvegarde.exporter(
                    dao.tousRayons(),
                    dao.tousProduits(),
                    BuildConfig.VERSION_NAME,
                    BuildConfig.COMMIT,
                    LocalDateTime.now(),
                )
                withContext(Dispatchers.IO) {
                    val flux = resolver.openOutputStream(destination, "wt")
                    if (flux == null) {
                        throw java.io.IOException("destination inaccessible")
                    }
                    flux.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                }
                informer("Sauvegarde exportée.")
            } catch (e: Exception) {
                informer("Export impossible : " + e.message)
            }
        }
    }

    /** Lit et contrôle le fichier ; l'import réel attend la confirmation. */
    fun preparerImport(resolver: ContentResolver, source: Uri) {
        viewModelScope.launch {
            try {
                val texte = withContext(Dispatchers.IO) {
                    val flux = resolver.openInputStream(source)
                    if (flux == null) {
                        throw java.io.IOException("fichier inaccessible")
                    }
                    flux.use { String(it.readBytes(), Charsets.UTF_8) }
                }
                _importEnAttente.value = Sauvegarde.lire(texte)
            } catch (e: Sauvegarde.ImportInvalide) {
                informer("Import refusé. " + e.message)
            } catch (e: Exception) {
                informer("Import impossible : " + e.message)
            }
        }
    }

    fun confirmerImport() {
        val contenu = _importEnAttente.value
        _importEnAttente.value = null
        if (contenu == null) {
            return
        }
        viewModelScope.launch {
            dao.remplacerTout(contenu.rayons, contenu.produits)
            _rayonsReplies.value = emptySet()
            informer("Import terminé : ${contenu.rayons.size} rayon(s), ${contenu.produits.size} produit(s).")
        }
    }

    fun annulerImport() {
        _importEnAttente.value = null
    }

    // ------------------------------------------------------------------ À propos (F8)

    private val _miseAJour = MutableStateFlow<MiseAJour.Etat>(MiseAJour.Etat.Inconnu)
    val miseAJour: StateFlow<MiseAJour.Etat> = _miseAJour.asStateFlow()

    fun signalerLienImpossible(adresse: String) {
        informer("Impossible d'ouvrir $adresse")
    }

    /** Uniquement sur demande (bouton) : jamais d'accès réseau automatique. */
    fun verifierMiseAJour() {
        if (_miseAJour.value == MiseAJour.Etat.EnCours) {
            return
        }
        _miseAJour.value = MiseAJour.Etat.EnCours
        viewModelScope.launch {
            _miseAJour.value = withContext(Dispatchers.IO) { MiseAJour.verifier(BuildConfig.VERSION_NAME) }
        }
    }
}
