import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import {
  Trajet,
  TrajetUI,
  AnnonceHistoriqueUI,
  PassagerTrajetUI,
} from '../models/trajet.model';

@Injectable({
  providedIn: 'root',
})
export class TrajetService {
  private readonly apiUrl = 'http://localhost:8080/api/trajets';

  constructor(private readonly http: HttpClient) {}

  getTrajetsTerminesConducteur(conducteurId: number): Observable<Trajet[]> {
    return this.http.get<Trajet[]>(
      `${this.apiUrl}/conducteur/${conducteurId}/termines`,
    );
  }

  getTrajetsTerminesPassager(passagerId: number): Observable<Trajet[]> {
    return this.http.get<Trajet[]>(
      `${this.apiUrl}/passager/${passagerId}/termines`,
    );
  }

  getTrajetsTerminesPassagerUI(passagerId: number): Observable<TrajetUI[]> {
    return this.getTrajetsTerminesPassager(passagerId).pipe(
      map((trajets) => trajets.map((t) => this.toTrajetUI(t, passagerId))),
    );
  }

  getAnnoncesTerminees(conducteurId: number):
    Observable<AnnonceHistoriqueUI[]> {
    return this.http
      .get<Trajet[]>(`${this.apiUrl}/conducteur/${conducteurId}
        /annonces-terminees`)
      .pipe(map((trajets) => this.regrouperParAnnonce(trajets)));
  }

  evaluerConducteur(
    trajetId: number,
    note: number,
    commentaire: string,
  ): Observable<Trajet> {
    const params = new HttpParams()
      .set('note', note.toString())
      .set('commentaire', commentaire || '');

    return this.http.post<Trajet>(
      `${this.apiUrl}/${trajetId}/evaluer-conducteur`,
      null,
      { params },
    );
  }

  evaluerPassager(
    trajetId: number,
    note: number,
    commentaire: string,
  ): Observable<Trajet> {
    const params = new HttpParams()
      .set('note', note.toString())
      .set('commentaire', commentaire || '');

    return this.http.post<Trajet>(
      `${this.apiUrl}/${trajetId}/evaluer-passager`,
      null,
      { params },
    );
  }

  private toTrajetUI(t: Trajet, utilisateurId: number): TrajetUI {
    const { annonce, passager } = t.reservationAcceptee;
    const estPassager = passager.id === utilisateurId;

    return {
      id: t.id,
      lieuDepart: annonce.lieuDepart,
      lieuArrivee: annonce.lieuArrivee,
      dateHeureDepart: new Date(annonce.dateHeureDepart),
      statutTrajet: t.statutTrajet,
      role: estPassager ? 'passager' : 'conducteur',
      autrePersonne: estPassager ? annonce.conducteur : passager,
      evaluationNote: estPassager
        ? t.evaluationNoteConducteur
        : t.evaluationNotePassager,
      evaluationCommentaire: estPassager
        ? t.evaluationCommentaireConducteur
        : t.evaluationCommentairePassager,
      peutEvaluer: estPassager
        ? t.evaluationNoteConducteur == null
        : t.evaluationNotePassager == null,
    };
  }

  private regrouperParAnnonce(trajets: Trajet[]): AnnonceHistoriqueUI[] {
    const groupes = new Map<number, AnnonceHistoriqueUI>();

    for (const t of trajets) {
      const { annonce, passager } = t.reservationAcceptee;

      if (!groupes.has(annonce.id)) {
        groupes.set(annonce.id, {
          annonceId: annonce.id,
          lieuDepart: annonce.lieuDepart,
          lieuArrivee: annonce.lieuArrivee,
          dateHeureDepart: new Date(annonce.dateHeureDepart),
          nombrePlacesTotal: annonce.nombrePlacesTotal,
          prixParPlace: annonce.prixParPlace,
          description: annonce.description,
          passagers: [],
        });
      }

      const passagerUI: PassagerTrajetUI = {
        trajetId: t.id,
        passagerId: passager.id,
        nom: passager.nom,
        prenom: passager.prenom,
        email: passager.email,
        statutTrajet: t.statutTrajet,
        evaluationNote: t.evaluationNotePassager,
        evaluationCommentaire: t.evaluationCommentairePassager,
        peutEvaluer: t.evaluationNotePassager == null,
      };

      groupes.get(annonce.id)!.passagers.push(passagerUI);
    }

    return Array.from(groupes.values());
  }
}