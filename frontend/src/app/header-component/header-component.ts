import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { Router, NavigationEnd, RouterLink } from '@angular/router';
import { filter } from 'rxjs/operators';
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
import { AuthentificationService } from '../authentification/services/authentification.service';
import { MessageCircle } from 'lucide-angular';
import { MessageNotificationService } from '../messagerie/service/message-notification-service';
import { count } from 'console';

@Component({
  selector: 'app-header-component',
  standalone: true,
  templateUrl: './header-component.html',
  styleUrls: ['./header-component.css'],
  imports: [LucideAngularModule, CommonModule, RouterLink],
})
export class HeaderComponent implements OnInit {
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
    messageCircle: MessageCircle
   
  };
  unreadMessagesCount = 0;
  menusDeroulants = {
    conducteur: false,
    passager: false,
    utilisateur: false,
  };

  afficherModaleDeconnexion = false;
  urlActuelle = '';
  @Output() deconnexionConfirmee = new EventEmitter<void>();

  constructor(
    private readonly routeur: Router,
    private readonly authentificationService: AuthentificationService,
    private readonly MessageNotificationService: MessageNotificationService,
  ) {
    this.routeur.events
      .pipe(filter((evenement) => evenement instanceof NavigationEnd))
      .subscribe((evenement: any) => {
        this.urlActuelle = evenement.urlAfterRedirects;
      });
  }

  ngOnInit(): void {
    this.urlActuelle = this.routeur.url;

    this.MessageNotificationService.unreadMessages$.subscribe((count) =>{
      this.unreadMessagesCount = count;
    });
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
