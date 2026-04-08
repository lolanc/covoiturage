import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { HeaderComponent } from '../../../header-component/header-component';

@Component({
  selector: 'app-politique-confidentialite',
  imports: [RouterLink, HeaderComponent],
  templateUrl: './politique-confidentialite.html',
  styleUrl: './politique-confidentialite.css',
})
export class PolitiqueConfidentialite {}
