import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class LocalisationService {
  private readonly URL_API_LOCALISATION = 'https://photon.komoot.io/api/';

  constructor(private readonly http: HttpClient) {}

  /**
   * Cette méthode effectue une recherche de lieux (adresses, villes)
   * via l'API Photon. Elle limite les résultats au territoire canadien
   * en utilisant ses les longitudes et latitudes maximales et
   * minimales, tout en traduisant les noms en français.
   * @param requete - La chaîne de caractères saisie par l'utilisateur.
   * @returns Un Observable contenant un tableau de résultats
   *          géographiques.
   */
  chercherLieux(requete: string): Observable<any[]> {
    const parametres = `?q=${requete}&lang=fr&limit=10&bbox=-141,41,-52,83`;

    return this.http
      .get<any>(`${this.URL_API_LOCALISATION}${parametres}`)
      .pipe(
        map((reponse) => {
          const vus = new Set<string>();
          return reponse.features
            .map((feature: any) => {
              const p = feature.properties;
              console.log('Photon props:', JSON.stringify(p)); 
              const parties = [p.name, p.state, p.country].filter(Boolean);

            // Pour une adresse : p.city = "Montréal"
            // Pour une ville  : p.name = "Montréal"
            // p.city est null pour les résultats de type ville
              const ville = p.city ?? p.name ?? '';

              return {
                label: parties.join(', '),
                ville: ville
              };
            })
            .filter((item: any) => {
              if (vus.has(item.label)) return false;
              vus.add(item.label);
              return true;
            });
        })
      );
  }
}
