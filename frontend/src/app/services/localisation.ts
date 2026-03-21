import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class LocalisationService {

  constructor(private readonly http: HttpClient) {}

  chercherLieux(requete: string) {
    return this.http
      .get<any[]>(
        `https://nominatim.openstreetmap.org/search?q=${requete}&format=json&addressdetails=1&countrycodes=ca&limit=5`
      )
      .pipe(
        map((res) => {
          const uniques = new Set<string>();

          return res
            .map((item: any) => {
              const address = item.address;

              const numero = address.house_number || '';
              const rue =
                address.road ||
                address.pedestrian ||
                address.cycleway ||
                address.footway ||
                '';

              // Ville extraite pour la recherche backend
              const ville =
                address.city ||
                address.town ||
                address.village ||
                '';

              if (!rue || !ville) return null;

              const label = `${numero ? numero + ' ' : ''}${rue}, ${ville}`;

              if (uniques.has(label)) return null;
              uniques.add(label);

              // ville retourné séparément pour l'envoi au backend
              return { label, ville };
            })
            .filter(Boolean);
        })
      );
  }
}