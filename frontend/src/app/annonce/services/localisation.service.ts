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
    const q = encodeURIComponent(requete.trim());
    const parametres = `?q=${q}&lang=fr&limit=10&bbox=-141,41,-52,83`;
    const typesVilleSeulement = new Set([
      'city',
      'town',
      'village',
      'municipality',
      'county',
      'state',
      'province',
      'region',
      'district',
      'country',
      'locality',
    ]);

    return this.http.get<any>(`${this.URL_API_LOCALISATION}${parametres}`).pipe(
      map((reponse) =>
        (reponse?.features ?? [])
          .filter((feature: any) => {
            const p = feature?.properties ?? {};
            const codePays = (
              p.countrycode ??
              p.country_code ??
              ''
            ).toLowerCase();
            const pays = (p.country ?? '').toLowerCase();
            return codePays === 'ca' || pays.includes('canada');
          })
          .filter((feature: any) => {
            const p = feature?.properties ?? {};
            const type = (p.type ?? '').toLowerCase();
            const nom = (p.name ?? '').trim();
            const rue = (p.street ?? '').trim();
            const numero = (p.housenumber ?? '').toString().trim();
            const ville = (
              p.city ??
              p.town ??
              p.village ??
              p.state ??
              ''
            ).trim();

            if (typesVilleSeulement.has(type)) {
              return false;
            }

            if (rue || numero) {
              return true;
            }

            return !!nom && nom.toLowerCase() !== ville.toLowerCase();
          })
          .map((feature: any) => {
            const p = feature?.properties ?? {};
            const nomLieu = (p.name ?? '').trim();
            const numero = (p.housenumber ?? '').toString().trim();
            const voie = (p.street ?? '').trim();
            const adresseRue = [numero, voie]
              .filter(Boolean)
              .join(' ')
              .replaceAll(/\s+/g, ' ')
              .trim();
            const name = (nomLieu || adresseRue).trim();
            const city = (
              p.city ??
              p.town ??
              p.village ??
              p.state ??
              ''
            ).trim();

            return {
              ...feature,
              properties: {
                ...p,
                name: name || (p.name ?? ''),
                city,
              },
            };
          }),
      ),
    );
  }
}
