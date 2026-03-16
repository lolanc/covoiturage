import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AffichageHistoriqueComponent } from './affichage-historique-component';
import { TrajetUI, PassagerTrajetUI } from '../../models/trajet.model';

describe('AffichageHistoriqueComponent', () => {
  let component!: AffichageHistoriqueComponent;
  let fixture!: ComponentFixture<AffichageHistoriqueComponent>;
  let mockTrajet!: TrajetUI;
  let mockPassager!: PassagerTrajetUI;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AffichageHistoriqueComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(AffichageHistoriqueComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();

    mockTrajet = {
      id: 1,
      lieuDepart: 'Montréal',
      lieuArrivee: 'Québec',
      dateHeureDepart: new Date('2024-01-15T08:00:00'),
      statutTrajet: 'TERMINE',
      role: 'passager',
      autrePersonne: { nom: 'Tremblay', prenom: 'Olivier' },
      evaluationNote: undefined,
      evaluationCommentaire: undefined,
      peutEvaluer: true,
    };

    mockPassager = {
      trajetId: 2,
      passagerId: 10,
      nom: 'Diallo',
      prenom: 'Ramatoulaye',
      email: 'rama@example.com',
      statutTrajet: 'TERMINE',
      evaluationNote: undefined,
      evaluationCommentaire: undefined,
      peutEvaluer: true,
    };
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('getStatutBadgeClass retourne statutTermine pour TERMINE', () => {
    expect(component.getStatutBadgeClass('TERMINE')).toBe('statutTermine');
  });

  it('getStatutBadgeClass retourne statutAbsent pour ABSENT', () => {
    expect(component.getStatutBadgeClass('ABSENT')).toBe('statutAbsent');
  });

  it('getStatutLabel retourne Effectué pour TERMINE', () => {
    expect(component.getStatutLabel('TERMINE')).toBe('Effectué');
  });

  it('getStatutLabel retourne Absent pour ABSENT', () => {
    expect(component.getStatutLabel('ABSENT')).toBe('Absent');
  });

  it('getRoleLabel retourne Passager en mode conducteur', () => {
    component.ongletActif = 'conducteur';
    expect(component.getRoleLabel()).toBe('Passager');
  });

  it('getRoleLabel retourne Conducteur en mode passager', () => {
    component.ongletActif = 'passager';
    expect(component.getRoleLabel()).toBe('Conducteur');
  });

  it('genererEtoiles retourne le bon nombre d\'étoiles', () => {
    expect(component.genererEtoiles(3)).toBe('⭐⭐⭐');
    expect(component.genererEtoiles(1)).toBe('⭐');
    expect(component.genererEtoiles(5)).toBe('⭐⭐⭐⭐⭐');
  });

  it('ouvrirModalEvaluationTrajet ouvre le modal avec le bon trajet', () => {
    component.ouvrirModalEvaluationTrajet(mockTrajet);
    expect(component.modalEvaluationOuverte).toBeTrue();
    expect(component.trajetAEvaluer).toEqual(mockTrajet);
    expect(component.passagerAEvaluer).toBeNull();
    expect(component.noteEvaluation).toBe(5);
    expect(component.commentaireEvaluation).toBe('');
  });

  it('ouvrirModalEvaluation ouvre le modal avec le bon passager', () => {
    component.ouvrirModalEvaluation(mockPassager);
    expect(component.modalEvaluationOuverte).toBeTrue();
    expect(component.passagerAEvaluer).toEqual(mockPassager);
    expect(component.trajetAEvaluer).toBeNull();
  });

  it('fermerModalEvaluation réinitialise le modal', () => {
    component.ouvrirModalEvaluationTrajet(mockTrajet);
    component.fermerModalEvaluation();
    expect(component.modalEvaluationOuverte).toBeFalse();
    expect(component.trajetAEvaluer).toBeNull();
    expect(component.passagerAEvaluer).toBeNull();
  });

  it('confirmerEvaluation émet le bon event pour un trajet passager', () => {
    spyOn(component.evaluer, 'emit');
    component.ouvrirModalEvaluationTrajet(mockTrajet);
    component.noteEvaluation = 4;
    component.commentaireEvaluation = 'Très bon trajet';
    component.confirmerEvaluation();

    expect(component.evaluer.emit).toHaveBeenCalledWith({
      trajetId: mockTrajet.id,
      note: 4,
      commentaire: 'Très bon trajet',
    });
    expect(component.modalEvaluationOuverte).toBeFalse();
  });

  it('confirmerEvaluation émet le bon event pour un passager (mode conducteur)', () => {
    spyOn(component.evaluer, 'emit');
    component.ouvrirModalEvaluation(mockPassager);
    component.noteEvaluation = 3;
    component.commentaireEvaluation = '';
    component.confirmerEvaluation();

    expect(component.evaluer.emit).toHaveBeenCalledWith({
      trajetId: mockPassager.trajetId,
      note: 3,
      commentaire: '',
    });
  });

  it('confirmerEvaluation ne fait rien si aucun trajet ni passager', () => {
    spyOn(component.evaluer, 'emit');
    component.confirmerEvaluation();
    expect(component.evaluer.emit).not.toHaveBeenCalled();
  });

  it('onChangerOnglet émet le bon onglet', () => {
    spyOn(component.changerOnglet, 'emit');
    component.onChangerOnglet('passager');
    expect(component.changerOnglet.emit).toHaveBeenCalledWith('passager');
  });

  it('onChangerUtilisateur émet le bon id', () => {
    spyOn(component.changerUtilisateur, 'emit');
    component.utilisateurId = 3;
    component.onChangerUtilisateur();
    expect(component.changerUtilisateur.emit).toHaveBeenCalledWith(3);
  });
});