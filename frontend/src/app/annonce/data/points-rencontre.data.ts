export interface PointRencontre {
  ville: string;
  province: string;
  lieu: string;
}

export const POINTS_RENCONTRE_CANADA: PointRencontre[] = [
  // Montréal
  { ville: 'Montréal', province: 'Québec', lieu: 'Station Berri-UQAM' },
  { ville: 'Montréal', province: 'Québec', lieu: 'Gare Centrale' },
  { ville: 'Montréal', province: 'Québec', lieu: 'Station Côte-Vertu' },
  { ville: 'Montréal', province: 'Québec', lieu: 'Station Lionel-Groulx' },
  {
    ville: 'Montréal',
    province: 'Québec',
    lieu: 'Station Namur - Burger King',
  },
  {
    ville: 'Montréal',
    province: 'Québec',
    lieu: 'Station Saint-Michel - Ess0',
  },

  // Laval
  { ville: 'Laval', province: 'Québec', lieu: 'Station Montmorency' },
  { ville: 'Laval', province: 'Québec', lieu: 'Carrefour Laval' },
  { ville: 'Laval', province: 'Québec', lieu: 'Centropolis' },

  // Québec
  { ville: 'Québec', province: 'Québec', lieu: 'Gare du Palais' },
  { ville: 'Québec', province: 'Québec', lieu: 'Université Laval' },
  { ville: 'Québec', province: 'Québec', lieu: 'Sainte-Foy Centre' },

  // Granby
  { ville: ' Granby', province: 'Québec', lieu: 'Sortie 68' },
  {
    ville: ' Granby',
    province: 'Québec',
    lieu: 'Cownsville , caisse Desjardins',
  },

  // Trois-Rivières
  {
    ville: 'Trois-Rivières',
    province: 'Québec',
    lieu: 'Petro-canada, coin Bellefeuille/ Sainte-Marguerite',
  },
  {
    ville: 'Trois-Rivières',
    province: 'Québec',
    lieu: 'Tim Hortons- Boulevard des chenaux',
  },
  { ville: 'Trois-Rivières', province: 'Québec', lieu: 'UQTR-Cubes' },

  // Gatineau
  { ville: 'Gatineau', province: 'Québec', lieu: 'Place du Portage' },
  {
    ville: 'Gatineau',
    province: 'Québec',
    lieu: 'McDonald’s st-Raymond, st-Joseph',
  },

  // Ottawa
  { ville: 'Ottawa', province: 'Ontario', lieu: 'Ottawa Station' },
  { ville: 'Ottawa', province: 'Ontario', lieu: 'Downtown Ottawa' },
  { ville: 'Ottawa', province: 'Ontario', lieu: 'Rideau Centre' },

  // Ontario
  { ville: 'Mississauga', province: 'Ontario', lieu: 'square One' },
  { ville: 'Branpton', province: 'Ontario', lieu: 'Brampton Go station' },
  { ville: 'Hamilton', province: 'Ontario', lieu: 'Hamilton Go centre' },

  // Chicoutimi
  {
    ville: 'Chicoutimi',
    province: 'Québec',
    lieu: 'UQAC (Université du Québec à Chicoutimi)',
  },
  {
    ville: 'Chicoutimi',
    province: 'Québec',
    lieu: 'Centre-ville de Chicoutimi',
  },
  { ville: 'Chicoutimi', province: 'Québec', lieu: 'Place du Royaume' },

  // Alberta
  { ville: 'Calgary', province: 'Alberta', lieu: 'Downtown Calgary' },
  { ville: 'Edmonton', province: 'Alberta', lieu: 'Downtown Edmonton' },

  { ville: 'Winnipeg', province: 'Manitoba', lieu: 'Union Station' },

  {
    ville: 'Vancouver',
    province: 'Colombie-Britanique',
    lieu: 'Pacific central Station',
  },
  { ville: 'surrey', province: 'Colombie-Britanique', lieu: 'Central City' },
  { ville: 'Ottawa', province: 'Ontario', lieu: 'Rideau Centre' },
];
