/*
 * Nom : support.js (moteur local des maquettes)
 * Usage : chargé par chaque docs/maquettes/*.dc.html (<script src="./support.js">).
 *         Permet d'ouvrir les maquettes directement dans un navigateur, sans le
 *         canevas en ligne. Ne gère que le sous-ensemble du format utilisé ici :
 *           - {{a.b.c}} dans le texte et les attributs, {{ true }} / {{ false }}
 *           - <sc-for list="{{x}}" as="y">, <sc-if value="{{x}}">
 *           - onClick / onInput / onSubmit
 *           - <helmet> (déplacé dans <head>), class Component extends DCLogic
 *         Ce fichier n'est PAS à publier sur le canevas en ligne : celui-ci
 *         fournit son propre support.js.
 * Date : 2026-12-02
 */
(function () {
  'use strict';

  class DCLogic {
    constructor(props) {
      if (props) {
        this.props = props;
      } else {
        this.props = {};
      }
      this.state = {};
      this._rendu = null;
    }

    setState(patch) {
      let ajout = patch;
      if (typeof patch === 'function') {
        ajout = patch(this.state);
      }
      this.state = Object.assign({}, this.state, ajout);
      if (this._rendu) {
        this._rendu();
      }
    }

    renderVals() {
      return {};
    }
  }
  window.DCLogic = DCLogic;

  const TROU_SEUL = /^\s*\{\{\s*([^}]+?)\s*\}\}\s*$/;
  const TROU = /\{\{\s*([^}]+?)\s*\}\}/g;

  function lire(expr, scope) {
    if (expr === 'true') {
      return true;
    }
    if (expr === 'false') {
      return false;
    }
    if (expr === 'null') {
      return null;
    }
    const morceaux = expr.split('.');
    let v = scope;
    for (let i = 0; i < morceaux.length; i++) {
      if (v === null || v === undefined) {
        return undefined;
      }
      v = v[morceaux[i]];
    }
    return v;
  }

  function enTexte(v) {
    if (v === null || v === undefined || v === false) {
      return '';
    }
    return String(v);
  }

  function interpoler(txt, scope) {
    return txt.replace(TROU, function (tout, expr) {
      return enTexte(lire(expr, scope));
    });
  }

  function poserAttributs(source, cible, scope) {
    for (let i = 0; i < source.attributes.length; i++) {
      const a = source.attributes[i];
      const nom = a.name;
      const seul = a.value.match(TROU_SEUL);

      if (/^on[a-z]+$/.test(nom)) {
        // onClick → click ; le parseur HTML met les noms d'attributs en minuscules
        const fn = lire(seul[1], scope);
        if (typeof fn === 'function') {
          cible.addEventListener(nom.slice(2), fn);
        }
        continue;
      }

      if (seul) {
        const v = lire(seul[1], scope);
        if (v === true) {
          if (nom.indexOf('aria-') === 0) {
            cible.setAttribute(nom, 'true');
          } else {
            cible.setAttribute(nom, '');
          }
        } else if (v === false || v === null || v === undefined) {
          if (nom.indexOf('aria-') === 0) {
            cible.setAttribute(nom, 'false');
          }
        } else {
          cible.setAttribute(nom, String(v));
        }
      } else if (a.value.indexOf('{{') >= 0) {
        cible.setAttribute(nom, interpoler(a.value, scope));
      } else {
        cible.setAttribute(nom, a.value);
      }

      if (nom === 'value' && 'value' in cible) {
        cible.value = cible.getAttribute('value');
      }
    }
  }

  function rendreEnfants(source, parent, scope) {
    source.childNodes.forEach(function (n) {
      rendreNoeud(n, parent, scope);
    });
  }

  function rendreNoeud(n, parent, scope) {
    if (n.nodeType === Node.TEXT_NODE) {
      parent.appendChild(document.createTextNode(interpoler(n.nodeValue, scope)));
      return;
    }
    if (n.nodeType !== Node.ELEMENT_NODE) {
      return;
    }
    const tag = n.localName;

    if (tag === 'sc-for') {
      const liste = lire(n.getAttribute('list').match(TROU_SEUL)[1], scope);
      const alias = n.getAttribute('as');
      if (Array.isArray(liste)) {
        liste.forEach(function (item, index) {
          const sousScope = Object.create(scope);
          sousScope[alias] = item;
          sousScope.index = index;
          rendreEnfants(n, parent, sousScope);
        });
      }
      return;
    }

    if (tag === 'sc-if') {
      const v = lire(n.getAttribute('value').match(TROU_SEUL)[1], scope);
      if (v) {
        rendreEnfants(n, parent, scope);
      }
      return;
    }

    const el = n.cloneNode(false);
    while (el.attributes.length > 0) {
      el.removeAttribute(el.attributes[0].name);
    }
    poserAttributs(n, el, scope);
    rendreEnfants(n, el, scope);
    parent.appendChild(el);
  }

  // Chemin d'index depuis la racine : permet de rendre le focus après un rendu
  function chemin(racine, el) {
    const ch = [];
    let n = el;
    while (n && n !== racine) {
      const p = n.parentNode;
      if (!p) {
        return null;
      }
      ch.unshift(Array.prototype.indexOf.call(p.childNodes, n));
      n = p;
    }
    if (n !== racine) {
      return null;
    }
    return ch;
  }

  function suivre(racine, ch) {
    let n = racine;
    for (let i = 0; i < ch.length; i++) {
      if (!n) {
        return null;
      }
      n = n.childNodes[ch[i]];
    }
    return n;
  }

  function demarrer() {
    const xdc = document.querySelector('x-dc');
    const script = document.querySelector('script[data-dc-script]');
    if (!xdc || !script) {
      return;
    }

    const helmet = xdc.querySelector('helmet');
    if (helmet) {
      while (helmet.firstChild) {
        document.head.appendChild(helmet.firstChild);
      }
      helmet.remove();
    }

    const modele = document.createElement('div');
    while (xdc.firstChild) {
      modele.appendChild(xdc.firstChild);
    }
    const racine = document.createElement('div');
    xdc.replaceWith(racine);

    const Component = new Function('DCLogic', script.textContent + '\nreturn Component;')(DCLogic);
    const instance = new Component({});

    function rendre() {
      let ch = null;
      let selDebut = null;
      let selFin = null;
      const actif = document.activeElement;
      if (actif && racine.contains(actif)) {
        ch = chemin(racine, actif);
        if ('selectionStart' in actif) {
          selDebut = actif.selectionStart;
          selFin = actif.selectionEnd;
        }
      }

      const frag = document.createDocumentFragment();
      rendreEnfants(modele, frag, instance.renderVals() || {});
      racine.replaceChildren(frag);

      if (ch) {
        const el = suivre(racine, ch);
        if (el && typeof el.focus === 'function') {
          el.focus();
          if (selDebut !== null && 'setSelectionRange' in el) {
            try {
              el.setSelectionRange(selDebut, selFin);
            } catch (e) {
              // champ sans sélection (ex. type=number) : on ignore
            }
          }
        }
      }
    }

    instance._rendu = rendre;
    rendre();
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', demarrer);
  } else {
    demarrer();
  }
})();
