import {
  Component,
  EventEmitter,
  HostBinding,
  OnInit,
  Output,
} from '@angular/core';
import { Router, NavigationEnd, RouterLink } from '@angular/router';
import { filter, Subscription, forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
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
import { MessageCircle } from 'lucide-angular';
import { MessageNotificationService } from '../messagerie/service/message-notification-service';
import { ReservationService } from '../reservation/service/reservation-service';
import { MessageService } from '../messagerie/service/message-service';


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

    messageCircle: MessageCircle,
  };

  unreadMessagesCount = 0;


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
    private readonly messageNotificationService: MessageNotificationService,
    private readonly reservationService: ReservationService,
    private readonly messageService: MessageService,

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

    this.messageNotificationService.unreadMessages$.subscribe(
      (count: number) => {
        this.unreadMessagesCount = count;
      },
    );

    if (this.authentificationService.estConnecte()) {
      this.authentificationService.getUserDetails().subscribe({
        next: (utilisateur: Utilisateur) => {
          this.utilisateurDetails = utilisateur;
          this.chargerIndicateurMessages(utilisateur.id);
        },
        error: () => {
          this.utilisateurDetails = null;
          this.unreadMessagesCount = 0;
          this.messageNotificationService.setUnreadMessagesCount(0);
        },
      });
    } else {
      this.utilisateurDetails = null;
    }
  }

  private chargerIndicateurMessages(conducteurId: number): void {
    this.reservationService
      .obtenirReservationsAccepteesConducteur(conducteurId)
      .subscribe({
        next: (reservations: any[]) => {
          if (!reservations || reservations.length === 0) {
            this.unreadMessagesCount = 0;
            this.messageNotificationService.setUnreadMessagesCount(0);
            return;
          }

          const requetesMessageries = reservations.map((reservation: any) =>
            this.messageService
              .obtenirMessagerieParReservation(reservation.idReservation)
              .pipe(
                catchError(() => of(null)),
                map((messagerie: any) => ({
                  reservationId: reservation.idReservation,
                  messagerie,
                })),
              ),
          );

          forkJoin(requetesMessageries).subscribe((resultats) => {
            const requetesMessages = resultats
              .filter((resultat: any) => resultat?.messagerie?.id)
              .map((resultat: any) =>
                this.messageService
                  .obtenirMessagesParMessagerie(resultat.messagerie.id)
                  .pipe(
                    catchError(() => of([])),
                    map((messages: any[]) => ({
                      reservationId: resultat.reservationId,
                      messages,
                    })),
                  ),
              );

            if (requetesMessages.length === 0) {
              this.unreadMessagesCount = 0;
              this.messageNotificationService.setUnreadMessagesCount(0);
              return;
            }

            forkJoin(requetesMessages).subscribe((conversations) => {
              let totalNonLus = 0;

              conversations.forEach((conversation: any) => {
                const derniereLecture = this.recupererDerniereLecture(
                  conversation.reservationId,
                );

                const nonLus = conversation.messages.filter(
                  (message: any) =>
                    message.expediteur?.id !== conducteurId &&
                    message.dateHeureEnvoi &&
                    (!derniereLecture ||
                      message.dateHeureEnvoi > derniereLecture),
                ).length;

                totalNonLus += nonLus;
              });

              this.unreadMessagesCount = totalNonLus;
              this.messageNotificationService.setUnreadMessagesCount(
                totalNonLus,
              );
            });
          });
        },
        error: () => {
          this.unreadMessagesCount = 0;
          this.messageNotificationService.setUnreadMessagesCount(0);
        },
      });
  }

  private getCleLecture(conversationId: number): string {
    return `conversation_lue_${conversationId}`;
  }

  private recupererDerniereLecture(conversationId: number): string | null {
    return localStorage.getItem(this.getCleLecture(conversationId));

  }
  

  private routeNormalisee(): string {
    return this.urlActuelle.split('?')[0].split('#')[0];
  }

  basculerMenu(type: keyof typeof this.menusDeroulants): void {
    Object.keys(this.menusDeroulants).forEach((cle) => {
      if (cle !== type) {
        this.menusDeroulants[
          cle as keyof typeof this.menusDeroulants
        ] = false;
      }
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

  obtenirInitiales(): string {
    if (!this.utilisateurConnecte() || !this.utilisateurDetails) {
      return '';

    }

    const prenom = this.utilisateurDetails.prenom || '';
    const nom = this.utilisateurDetails.nom || '';

    const initialePrenom = prenom.charAt(0).toUpperCase();
    const initialeNom = nom.charAt(0).toUpperCase();


    return (initialePrenom + initialeNom) || '';
  }
}

