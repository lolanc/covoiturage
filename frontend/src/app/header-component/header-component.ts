import {
  Component,
  EventEmitter,
  HostBinding,
  OnDestroy,
  OnInit,
  Output,
} from '@angular/core';
import { Router, NavigationEnd, RouterLink } from '@angular/router';
import { filter, Subscription } from 'rxjs';
import {
  Car,
  ChevronDown,
  CirclePlus,
  History,
  LayoutGrid,
  LogIn,
  LogOut,
  LucideAngularModule,
  Search,
  User,
  UserPlus,
  X,
} from 'lucide-angular';
import { CommonModule } from '@angular/common';
import {
  AuthentificationService,
  Utilisateur,
} from '../authentification/services/authentification.service';

@Component({
  selector: 'app-header-component',
  standalone: true,
  templateUrl: './header-component.html',
  styleUrls: ['./header-component.css'],
  imports: [LucideAngularModule, CommonModule, RouterLink],
})
export class HeaderComponent implements OnInit, OnDestroy {
  readonly icones = {
    car: Car,
    chevronDown: ChevronDown,
    circlePlus: CirclePlus,
    history: History,
    layoutGrid: LayoutGrid,
    logIn: LogIn,
    logOut: LogOut,
    search: Search,
    user: User,
    userPlus: UserPlus,
    x: X,
  };

  menusDeroulants = {
    conducteur: false,
    passager: false,
    utilisateur: false,
  };

  afficherModaleDeconnexion = false;
  urlActuelle = '';
  utilisateurDetails: Utilisateur | null = null;

  @HostBinding('class.visiteur')
  get estVisiteur(): boolean {
    return !this.authentificationService.estConnecte();
  }

  @Output() deconnexionConfirmee = new EventEmitter<void>();

  private readonly navigationSubscription: Subscription;

  constructor(
    private readonly routeur: Router,
    private readonly authentificationService: AuthentificationService,
  ) {
    this.navigationSubscription = this.routeur.events
      .pipe(
        filter(
          (evenement): evenement is NavigationEnd =>
            evenement instanceof NavigationEnd,
        ),
      )
      .subscribe((evenement) => {
        this.urlActuelle = evenement.urlAfterRedirects;
      });
  }

  ngOnInit(): void {
    this.urlActuelle = this.routeur.url;
    if (this.authentificationService.estConnecte()) {
      this.authentificationService.getUserDetails().subscribe({
        next: (utilisateur) => {
          this.utilisateurDetails = utilisateur;
        },
        error: () => {
          this.utilisateurDetails = null;
        },
      });
    }
  }

  ngOnDestroy(): void {
    this.navigationSubscription.unsubscribe();
  }

  obtenirInitiales(): string {
    if (!this.utilisateurDetails) return '';
    return (
      this.utilisateurDetails.prenom.charAt(0) +
      this.utilisateurDetails.nom.charAt(0)
    ).toUpperCase();
  }

  private routeNormalisee(): string {
    return this.urlActuelle.split('?')[0].split('#')[0];
  }

  basculerMenu(type: keyof typeof this.menusDeroulants): void {
    Object.keys(this.menusDeroulants).forEach((cle) => {
      if (cle !== type)
        this.menusDeroulants[cle as keyof typeof this.menusDeroulants] = false;
    });
    this.menusDeroulants[type] = !this.menusDeroulants[type];
  }

  estModeConducteurActif(): boolean {
    const routeCourante = this.routeNormalisee();
    return (
      routeCourante === '/annonces' ||
      routeCourante === '/annoncer' ||
      routeCourante.startsWith('/modifier-annonce')
    );
  }

  estModePassagerActif(): boolean {
    const routeCourante = this.routeNormalisee();
    return (
      routeCourante === '/' ||
      routeCourante === '/rechercher' ||
      routeCourante === '/reservations' ||
      routeCourante.startsWith('/reservation-confirmation')
    );
  }

  estHistoriqueActif(): boolean {
    return this.routeNormalisee() === '/historique';
  }

  utilisateurConnecte(): boolean {
    return this.authentificationService.estConnecte();
  }

  confirmerDeconnexion(): void {
    this.afficherModaleDeconnexion = true;
    this.menusDeroulants.utilisateur = false;
  }

  validerDeconnexion(): void {
    this.afficherModaleDeconnexion = false;
    this.deconnexionConfirmee.emit();
    this.authentificationService.deconnecterUtilisateur().subscribe({
      next: () => this.routeur.navigate(['/connexion']),
      error: () => this.routeur.navigate(['/connexion']),
    });
  }
}
